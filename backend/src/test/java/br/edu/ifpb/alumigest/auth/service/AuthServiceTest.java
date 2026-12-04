package br.edu.ifpb.alumigest.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.dto.AuthUserResponse;
import br.edu.ifpb.alumigest.auth.dto.ChangePasswordRequestDTO;
import br.edu.ifpb.alumigest.auth.dto.ChangePasswordResponse;
import br.edu.ifpb.alumigest.auth.dto.LoginRequest;
import br.edu.ifpb.alumigest.auth.dto.LoginResponse;
import br.edu.ifpb.alumigest.auth.exception.InvalidCredentialsException;
import br.edu.ifpb.alumigest.auth.exception.InvalidTokenException;
import br.edu.ifpb.alumigest.auth.repository.UserRepository;
import br.edu.ifpb.alumigest.common.exception.BusinessException;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService [US-48.2] - Autenticação e consulta do operador")
class AuthServiceTest {

  private static final String DUMMY_HASH = "$2a$10$dummyTimingGuardHashValueForTests00000000000";
  private static final String USER_HASH = "$2a$10$storedBcryptHashValueForActiveOperator000000";

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private JwtService jwtService;

  private AuthService authService;
  private User activeUser;
  private UUID userId;

  @BeforeEach
  void setUp() {
    when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
    authService = new AuthService(userRepository, passwordEncoder, jwtService);
    clearInvocations(passwordEncoder);

    userId = UUID.randomUUID();
    activeUser = new User("Operador AlumiGest", "admin@alumigest.com", USER_HASH);
    ReflectionTestUtils.setField(activeUser, "id", userId);
  }

  @Nested
  @DisplayName("Login (POST /api/v1/auth/login)")
  class LoginTests {

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve autenticar operador ativo com credenciais válidas"
            + " e emitir JWT Bearer")
    void shouldAuthenticateActiveUserWithValidCredentials() {
      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaForte@2026", USER_HASH)).thenReturn(true);
      when(jwtService.generateToken(activeUser)).thenReturn("jwt.signed.token");
      when(jwtService.getExpiration()).thenReturn(Duration.ofHours(8));

      LoginResponse response =
          authService.login(new LoginRequest("  ADMIN@AlumiGest.com  ", "SenhaForte@2026"));

      assertThat(response.token()).isEqualTo("jwt.signed.token");
      assertThat(response.tokenType()).isEqualTo("Bearer");
      assertThat(response.expiresIn()).isEqualTo(28_800L);
      assertThat(response.user()).isEqualTo(
          new AuthUserResponse(userId, "Operador AlumiGest", "admin@alumigest.com"));
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve recusar e-mail inexistente ou conta inativa com mensagem"
            + " uniforme e equalização de tempo")
    void shouldRejectUnknownOrInactiveUserWithUniformMessage() {
      when(userRepository.findByEmailAndIsActiveTrue("desconhecido@alumigest.com"))
          .thenReturn(Optional.empty());
      when(passwordEncoder.matches("QualquerSenha", DUMMY_HASH)).thenReturn(false);

      LoginRequest request = new LoginRequest("desconhecido@alumigest.com", "QualquerSenha");

      assertThatThrownBy(() -> authService.login(request))
          .isInstanceOf(InvalidCredentialsException.class)
          .hasMessage("E-mail ou senha inválidos");
      verify(passwordEncoder).matches("QualquerSenha", DUMMY_HASH);
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve recusar senha incorreta com a mesma mensagem uniforme")
    void shouldRejectWrongPasswordWithUniformMessage() {
      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaErrada", USER_HASH)).thenReturn(false);

      LoginRequest request = new LoginRequest("admin@alumigest.com", "SenhaErrada");

      assertThatThrownBy(() -> authService.login(request))
          .isInstanceOf(InvalidCredentialsException.class)
          .hasMessage("E-mail ou senha inválidos");
    }

    private static Stream<Arguments> oversizedPasswords() {
      return Stream.of(
          Arguments.of("40 caracteres acentuados (80 bytes UTF-8)", "á".repeat(40)),
          Arguments.of("72 caracteres com 1 acento (73 bytes UTF-8)", "a".repeat(71) + "á"),
          Arguments.of("73 caracteres ASCII (73 bytes)", "A".repeat(73)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("oversizedPasswords")
    @DisplayName(
        "[Defesa em Profundidade] Deve rejeitar senha acima de 72 bytes UTF-8 com"
            + " InvalidCredentialsException sem invocar BCrypt")
    void shouldRejectPasswordExceeding72Utf8BytesWithoutCallingBcrypt(
        String scenario, String oversizedPassword) {
      LoginRequest request = new LoginRequest("admin@alumigest.com", oversizedPassword);

      assertThatThrownBy(() -> authService.login(request))
          .isInstanceOf(InvalidCredentialsException.class)
          .hasMessage("E-mail ou senha inválidos");

      verify(passwordEncoder, never()).matches(anyString(), anyString());
      verify(userRepository, never()).findByEmailAndIsActiveTrue(anyString());
    }

    @Test
    @DisplayName(
        "[Defesa em Profundidade] Não deve propagar IllegalArgumentException do"
            + " BCryptPasswordEncoder real para senha multi-byte acima de 72 bytes")
    void shouldNeverThrowIllegalArgumentExceptionWithRealBcryptEncoder() {
      AuthService realBcryptService =
          new AuthService(userRepository, new BCryptPasswordEncoder(), jwtService);
      LoginRequest request = new LoginRequest("admin@alumigest.com", "á".repeat(40));

      assertThatThrownBy(() -> realBcryptService.login(request))
          .isInstanceOf(InvalidCredentialsException.class)
          .hasMessage("E-mail ou senha inválidos");
    }
  }

  @Nested
  @DisplayName("Operador autenticado (GET /api/v1/auth/me)")
  class AuthenticatedUserTests {

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve retornar dados públicos do operador ativo normalizando"
            + " o e-mail")
    void shouldReturnActiveAuthenticatedUser() {
      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));

      AuthUserResponse user = authService.getAuthenticatedUser("  Admin@AlumiGest.com ");

      assertThat(user.id()).isEqualTo(userId);
      assertThat(user.name()).isEqualTo("Operador AlumiGest");
      assertThat(user.email()).isEqualTo("admin@alumigest.com");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName(
        "[Análise de Valor Limite] Deve lançar InvalidTokenException quando o e-mail do"
            + " contexto for nulo ou em branco")
    void shouldRejectBlankEmail(String email) {
      assertThatThrownBy(() -> authService.getAuthenticatedUser(email))
          .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve lançar InvalidTokenException quando a conta for desativada"
            + " ou não existir mais")
    void shouldRejectWhenUserNotActiveOrMissing() {
      when(userRepository.findByEmailAndIsActiveTrue("inativo@alumigest.com"))
          .thenReturn(Optional.empty());

      assertThatThrownBy(() -> authService.getAuthenticatedUser("inativo@alumigest.com"))
          .isInstanceOf(InvalidTokenException.class);
    }
  }

  @Nested
  @DisplayName("Alteração de senha (PUT /api/v1/auth/password) [US-49.1]")
  class ChangePasswordTests {

    private static final String NEW_USER_HASH =
        "$2a$10$newEncodedBcryptHashValueForActiveOperator00";

    @ParameterizedTest
    @ValueSource(strings = {
        "admin@alumigest.com",
        "ADMIN@ALUMIGEST.COM",
        "  Admin@AlumiGest.com  "
    })
    @DisplayName(
        "[Partição de Equivalência] Deve alterar o hash BCrypt, atualizar updatedAt e"
            + " normalizar o e-mail da sessão")
    void shouldChangePasswordAndUpdateTimestamp(String sessionEmail) {
      OffsetDateTime pastTimestamp = OffsetDateTime.now(ZoneOffset.UTC).minusMinutes(5);
      ReflectionTestUtils.setField(activeUser, "updatedAt", pastTimestamp);

      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", "NovaSenha@2026", "NovaSenha@2026");

      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaAtual@2026", USER_HASH)).thenReturn(true);
      when(passwordEncoder.matches("NovaSenha@2026", USER_HASH)).thenReturn(false);
      when(passwordEncoder.encode("NovaSenha@2026")).thenReturn(NEW_USER_HASH);
      when(jwtService.generateToken(activeUser)).thenReturn("rotated.jwt.token");
      when(jwtService.getExpiration()).thenReturn(Duration.ofHours(8));

      ChangePasswordResponse response = authService.changePassword(sessionEmail, request);

      assertThat(activeUser.getPasswordHash()).isEqualTo(NEW_USER_HASH);
      assertThat(activeUser.getUpdatedAt()).isNotNull().isAfter(pastTimestamp);
      assertThat(response.message()).isEqualTo("Senha alterada com sucesso.");
      assertThat(response.updatedAt()).isEqualTo(activeUser.getUpdatedAt());
      assertThat(response.token()).isEqualTo("rotated.jwt.token");
      assertThat(response.tokenType()).isEqualTo("Bearer");
      assertThat(response.expiresIn()).isEqualTo(28_800L);
      verify(userRepository).saveAndFlush(activeUser);
    }

    @Test
    @DisplayName(
        "[Error Guessing] Deve preservar espaços literais na senha atual e na nova senha"
            + " sem aplicar trim indevido")
    void shouldPreserveWhitespaceCharactersInPasswords() {
      String currentWithSpace = " SenhaAtual@2026 ";
      String newWithSpace = " Nova Senha @2026 ";
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          currentWithSpace, newWithSpace, newWithSpace);

      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches(currentWithSpace, USER_HASH)).thenReturn(true);
      when(passwordEncoder.matches(newWithSpace, USER_HASH)).thenReturn(false);
      when(passwordEncoder.encode(newWithSpace)).thenReturn(NEW_USER_HASH);
      when(jwtService.generateToken(activeUser)).thenReturn("rotated.jwt.token");
      when(jwtService.getExpiration()).thenReturn(Duration.ofHours(8));

      authService.changePassword("admin@alumigest.com", request);

      verify(passwordEncoder).encode(newWithSpace);
      verify(userRepository).saveAndFlush(activeUser);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    @DisplayName(
        "[Análise de Valor Limite] Deve lançar InvalidTokenException quando o e-mail da"
            + " sessão for nulo ou em branco")
    void shouldRejectBlankSessionEmail(String invalidEmail) {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", "NovaSenha@2026", "NovaSenha@2026");

      assertThatThrownBy(() -> authService.changePassword(invalidEmail, request))
          .isInstanceOf(InvalidTokenException.class)
          .hasMessage("Sessão inválida ou expirada.");

      verifyNoInteractions(userRepository, passwordEncoder);
    }

    @ParameterizedTest
    @CsvSource({
        "NovaSenha@2026, OutraSenha@2026",
        "NovaSenha@2026, novasenha@2026",
        "'NovaSenha@2026 ', NovaSenha@2026"
    })
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar confirmação divergente (case-sensitive e"
            + " espaços) antes de consultar o banco")
    void shouldRejectDivergentConfirmation(String newPassword, String confirmNewPassword) {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", newPassword, confirmNewPassword);

      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessage("A confirmação da nova senha não confere.");

      verifyNoInteractions(userRepository, passwordEncoder);
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve lançar InvalidTokenException quando a conta não existir"
            + " ou estiver inativa")
    void shouldRejectWhenUserNotFoundOrInactive() {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", "NovaSenha@2026", "NovaSenha@2026");
      when(userRepository.findByEmailAndIsActiveTrue("inativo@alumigest.com"))
          .thenReturn(Optional.empty());

      assertThatThrownBy(() -> authService.changePassword("inativo@alumigest.com", request))
          .isInstanceOf(InvalidTokenException.class)
          .hasMessage("Sessão inválida ou usuário inativo.");

      verifyNoInteractions(passwordEncoder);
      verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar alteração quando a senha atual estiver"
            + " incorreta e manter o hash vigente intacto")
    void shouldRejectWhenCurrentPasswordIsIncorrect() {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaErrada@2026", "NovaSenha@2026", "NovaSenha@2026");

      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaErrada@2026", USER_HASH)).thenReturn(false);

      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessage("A senha atual informada está incorreta.");

      assertThat(activeUser.getPasswordHash()).isEqualTo(USER_HASH);
      verify(passwordEncoder, never()).encode(anyString());
      verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar quando a nova senha for igual à senha atual"
            + " vigente")
    void shouldRejectWhenNewPasswordEqualsCurrentPassword() {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", "SenhaAtual@2026", "SenhaAtual@2026");

      when(userRepository.findByEmailAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaAtual@2026", USER_HASH)).thenReturn(true);

      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessage("A nova senha deve ser diferente da senha atual.");

      assertThat(activeUser.getPasswordHash()).isEqualTo(USER_HASH);
      verify(passwordEncoder, never()).encode(anyString());
      verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    private static Stream<Arguments> oversizedChangePasswordRequests() {
      String multiByte80 = "á".repeat(40);
      String seventyThreeBytes = "a".repeat(71) + "á";
      return Stream.of(
          Arguments.of(
              "currentPassword com 40 acentos (80 bytes UTF-8)",
              new ChangePasswordRequestDTO(multiByte80, "NovaSenha@2026", "NovaSenha@2026")),
          Arguments.of(
              "newPassword com 40 acentos (80 bytes UTF-8)",
              new ChangePasswordRequestDTO("SenhaAtual@2026", multiByte80, multiByte80)),
          Arguments.of(
              "newPassword com 72 chars e 1 acento (73 bytes UTF-8)",
              new ChangePasswordRequestDTO(
                  "SenhaAtual@2026", seventyThreeBytes, seventyThreeBytes)),
          Arguments.of(
              "currentPassword com 73 chars ASCII (73 bytes)",
              new ChangePasswordRequestDTO("A".repeat(73), "NovaSenha@2026", "NovaSenha@2026")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("oversizedChangePasswordRequests")
    @DisplayName(
        "[Defesa em Profundidade] Deve rejeitar senhas acima de 72 bytes UTF-8 com"
            + " BusinessException (422) antes de invocar BCrypt")
    void shouldRejectOversizedUtf8PasswordsWithBusinessExceptionBeforeBcrypt(
        String scenario, ChangePasswordRequestDTO request) {
      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessageContaining("72 bytes");

      verifyNoInteractions(userRepository, passwordEncoder, jwtService);
    }

    @Test
    @DisplayName(
        "[Defesa em Profundidade] Não deve propagar IllegalArgumentException do"
            + " BCryptPasswordEncoder real para nova senha ou senha atual multi-byte > 72 bytes")
    void shouldNeverThrowIllegalArgumentExceptionWithRealBcryptOnChangePassword() {
      AuthService realBcryptService =
          new AuthService(userRepository, new BCryptPasswordEncoder(), jwtService);
      String multiByte80 = "á".repeat(40);

      ChangePasswordRequestDTO oversizedNew =
          new ChangePasswordRequestDTO("SenhaAtual@2026", multiByte80, multiByte80);
      ChangePasswordRequestDTO oversizedCurrent =
          new ChangePasswordRequestDTO(multiByte80, "NovaSenha@2026", "NovaSenha@2026");

      assertThatThrownBy(
              () -> realBcryptService.changePassword("admin@alumigest.com", oversizedNew))
          .isInstanceOf(BusinessException.class);
      assertThatThrownBy(
              () -> realBcryptService.changePassword("admin@alumigest.com", oversizedCurrent))
          .isInstanceOf(BusinessException.class);
    }
  }
}
