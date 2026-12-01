package br.edu.ifpb.alumigest.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.dto.AuthUserResponse;
import br.edu.ifpb.alumigest.auth.dto.LoginRequest;
import br.edu.ifpb.alumigest.auth.dto.LoginResponse;
import br.edu.ifpb.alumigest.auth.exception.InvalidCredentialsException;
import br.edu.ifpb.alumigest.auth.exception.InvalidTokenException;
import br.edu.ifpb.alumigest.auth.repository.UserRepository;
import br.edu.ifpb.alumigest.auth.dto.ChangePasswordRequestDTO;
import br.edu.ifpb.alumigest.common.exception.BusinessException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("desconhecido@alumigest.com"))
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaErrada", USER_HASH)).thenReturn(false);

      LoginRequest request = new LoginRequest("admin@alumigest.com", "SenhaErrada");

      assertThatThrownBy(() -> authService.login(request))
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("inativo@alumigest.com"))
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

      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaAtual@2026", USER_HASH)).thenReturn(true);
      when(passwordEncoder.matches("NovaSenha@2026", USER_HASH)).thenReturn(false);
      when(passwordEncoder.encode("NovaSenha@2026")).thenReturn(NEW_USER_HASH);

      authService.changePassword(sessionEmail, request);

      assertThat(activeUser.getPasswordHash()).isEqualTo(NEW_USER_HASH);
      assertThat(activeUser.getUpdatedAt()).isNotNull().isAfter(pastTimestamp);
      verify(userRepository).save(activeUser);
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

      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches(currentWithSpace, USER_HASH)).thenReturn(true);
      when(passwordEncoder.matches(newWithSpace, USER_HASH)).thenReturn(false);
      when(passwordEncoder.encode(newWithSpace)).thenReturn(NEW_USER_HASH);

      authService.changePassword("admin@alumigest.com", request);

      verify(passwordEncoder).encode(newWithSpace);
      verify(userRepository).save(activeUser);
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
      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("inativo@alumigest.com"))
          .thenReturn(Optional.empty());

      assertThatThrownBy(() -> authService.changePassword("inativo@alumigest.com", request))
          .isInstanceOf(InvalidTokenException.class)
          .hasMessage("Sessão inválida ou usuário inativo.");

      verifyNoInteractions(passwordEncoder);
      verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar alteração quando a senha atual estiver"
            + " incorreta e manter o hash vigente intacto")
    void shouldRejectWhenCurrentPasswordIsIncorrect() {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaErrada@2026", "NovaSenha@2026", "NovaSenha@2026");

      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaErrada@2026", USER_HASH)).thenReturn(false);

      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessage("A senha atual informada está incorreta.");

      assertThat(activeUser.getPasswordHash()).isEqualTo(USER_HASH);
      verify(passwordEncoder, never()).encode(anyString());
      verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar quando a nova senha for igual à senha atual"
            + " vigente")
    void shouldRejectWhenNewPasswordEqualsCurrentPassword() {
      ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
          "SenhaAtual@2026", "SenhaAtual@2026", "SenhaAtual@2026");

      when(userRepository.findByEmailIgnoreCaseAndIsActiveTrue("admin@alumigest.com"))
          .thenReturn(Optional.of(activeUser));
      when(passwordEncoder.matches("SenhaAtual@2026", USER_HASH)).thenReturn(true);

      assertThatThrownBy(() -> authService.changePassword("admin@alumigest.com", request))
          .isInstanceOf(BusinessException.class)
          .hasMessage("A nova senha deve ser diferente da senha atual.");

      assertThat(activeUser.getPasswordHash()).isEqualTo(USER_HASH);
      verify(passwordEncoder, never()).encode(anyString());
      verify(userRepository, never()).save(any(User.class));
    }
  }
}
