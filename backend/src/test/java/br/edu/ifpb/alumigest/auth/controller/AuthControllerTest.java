package br.edu.ifpb.alumigest.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ifpb.alumigest.auth.config.JwtProperties;
import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.dto.AuthUserResponse;
import br.edu.ifpb.alumigest.auth.exception.InvalidTokenException;
import br.edu.ifpb.alumigest.auth.repository.UserRepository;
import br.edu.ifpb.alumigest.auth.security.JwtAuthenticationFilter;
import br.edu.ifpb.alumigest.auth.service.AuthService;
import br.edu.ifpb.alumigest.auth.service.JwtService;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController [US-48.2] - Reuso de AuthenticatedOperator em /api/v1/auth/me")
class AuthControllerTest {

  private static final String SECRET =
      "alumigest-unit-test-jwt-secret-key-with-more-than-32-bytes-0123456789";

  @Mock
  private AuthService authService;

  @Mock
  private UserRepository userRepository;

  private JwtService jwtService;
  private AuthController authController;

  @BeforeEach
  void setUp() {
    SecurityContextHolder.clearContext();
    JwtProperties properties = new JwtProperties();
    properties.setSecret(SECRET);
    properties.setExpiration(Duration.ofHours(8));
    jwtService = new JwtService(properties, Clock.systemUTC());
    authController = new AuthController(authService);
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  @DisplayName(
      "[Performance / Segurança] GET /api/v1/auth/me com JWT real deve reutilizar"
          + " AuthenticatedOperator sem segunda consulta ao UserRepository")
  void shouldReuseAuthenticatedOperatorFromJwtFilterWithoutSecondQuery() throws Exception {
    UUID userId = UUID.randomUUID();
    User user = new User("Operador AlumiGest", "admin@alumigest.com", "$2a$10$hash");
    ReflectionTestUtils.setField(user, "id", userId);

    String realJwt = jwtService.generateToken(user);
    when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
        .thenReturn(Optional.of(user));

    JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtService, userRepository);
    MockMvc mockMvc = MockMvcBuilders.standaloneSetup(authController)
        .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
        .addFilters(jwtFilter)
        .addFilters((request, response, chain) -> {
          Authentication auth = SecurityContextHolder.getContext().getAuthentication();
          if (auth != null) {
            ((org.springframework.mock.web.MockHttpServletRequest) request)
                .setUserPrincipal(auth);
          }
          chain.doFilter(request, response);
        })
        .build();

    mockMvc.perform(get("/api/v1/auth/me")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + realJwt))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(userId.toString()))
        .andExpect(jsonPath("$.name").value("Operador AlumiGest"))
        .andExpect(jsonPath("$.email").value("admin@alumigest.com"));

    verify(userRepository, times(1)).findByEmailAndIsActiveTrue("admin@alumigest.com");
    verify(authService, never()).getAuthenticatedUser(anyString());
  }

  @Test
  @DisplayName(
      "[Compatibilidade] Deve manter fallback para AuthService quando principal não for"
          + " AuthenticatedOperator (ex.: @WithMockOperator)")
  void shouldFallbackToAuthServiceForNonOperatorPrincipal() {
    UUID userId = UUID.randomUUID();
    AuthUserResponse expected =
        new AuthUserResponse(userId, "Operador Mock", "admin@alumigest.com");
    when(authService.getAuthenticatedUser("admin@alumigest.com")).thenReturn(expected);

    Authentication mockPrincipalAuth = new UsernamePasswordAuthenticationToken(
        "admin@alumigest.com",
        null,
        List.of(new SimpleGrantedAuthority("ROLE_USER")));

    ResponseEntity<AuthUserResponse> response = authController.me(mockPrincipalAuth);

    assertThat(response.getBody()).isEqualTo(expected);
    verify(authService, times(1)).getAuthenticatedUser("admin@alumigest.com");
  }

  @Test
  @DisplayName("[Segurança] Deve lançar InvalidTokenException quando autenticação for nula")
  void shouldRejectNullAuthentication() {
    assertThatThrownBy(() -> authController.me(null))
        .isInstanceOf(InvalidTokenException.class);
  }
}
