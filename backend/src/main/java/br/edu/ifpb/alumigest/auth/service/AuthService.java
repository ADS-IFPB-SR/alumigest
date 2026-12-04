package br.edu.ifpb.alumigest.auth.service;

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
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de autenticação do operador único do AlumiGest (US-48.2).
 *
 * <p>Garante resposta uniforme ({@code E-mail ou senha inválidos}) para e-mail inexistente, conta
 * inativa ou senha incorreta, sem jamais registrar senhas ou hashes em logs.
 */
@Service
public class AuthService {

  public static final String TOKEN_TYPE_BEARER = "Bearer";
  public static final int MAX_BCRYPT_BYTES = 72;

  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final String dummyPasswordHash;

  /**
   * Cria o serviço de autenticação.
   *
   * @param userRepository repositório de contas de acesso
   * @param passwordEncoder codificador BCrypt
   * @param jwtService emissor de tokens JWT
   */
  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.dummyPasswordHash = passwordEncoder.encode("timing-guard-" + UUID.randomUUID());
  }

  /**
   * Valida as credenciais informadas e emite um token JWT assinado.
   *
   * @param request credenciais de login
   * @return resposta contendo token JWT, tipo, validade em segundos e dados públicos do operador
   * @throws InvalidCredentialsException se o e-mail não existir, a conta estiver inativa ou a senha
   *     não conferir
   */
  @Transactional(readOnly = true)
  public LoginResponse login(LoginRequest request) {
    if (request.password() == null
        || request.password().getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
      log.warn("Tentativa de autenticação recusada: senha excede o limite de bytes do BCrypt.");
      throw new InvalidCredentialsException();
    }

    String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
    Optional<User> userOpt = userRepository.findByEmailAndIsActiveTrue(normalizedEmail);

    if (userOpt.isEmpty()) {
      if (dummyPasswordHash != null) {
        passwordEncoder.matches(request.password(), dummyPasswordHash);
      }
      log.warn("Tentativa de autenticação recusada: credenciais inválidas.");
      throw new InvalidCredentialsException();
    }

    User user = userOpt.get();
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      log.warn("Tentativa de autenticação recusada: credenciais inválidas.");
      throw new InvalidCredentialsException();
    }

    String token = jwtService.generateToken(user);
    long expiresIn = jwtService.getExpiration().toSeconds();
    return new LoginResponse(token, TOKEN_TYPE_BEARER, expiresIn, AuthUserResponse.from(user));
  }

  /**
   * Recupera os dados públicos do operador autenticado a partir do subject (e-mail) do token.
   *
   * @param email e-mail extraído do {@code SecurityContext}
   * @return dados públicos do operador ativo
   * @throws InvalidTokenException se o e-mail estiver vazio ou a conta não estiver ativa
   */
  @Transactional(readOnly = true)
  public AuthUserResponse getAuthenticatedUser(String email) {
    if (email == null || email.isBlank()) {
      throw new InvalidTokenException("Sessão inválida ou expirada.");
    }
    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    return userRepository
        .findByEmailAndIsActiveTrue(normalizedEmail)
        .map(AuthUserResponse::from)
        .orElseThrow(() -> new InvalidTokenException("Sessão inválida ou usuário inativo."));
  }

  /**
   * Altera a senha do operador autenticado após validar a senha atual vigente (US-49),
   * invalidando tokens JWT emitidos anteriormente e emitindo um novo token para manter a sessão
   * atual ativa.
   *
   * @param email e-mail extraído do {@code SecurityContext}
   * @param request payload com senha atual, nova senha e confirmação
   * @return confirmação da alteração contendo {@code updatedAt} e novo token JWT Bearer
   * @throws InvalidTokenException se a sessão for inválida ou a conta estiver inativa
   * @throws BusinessException se alguma senha exceder 72 bytes UTF-8, a confirmação divergir, a
   *     senha atual estiver incorreta ou a nova senha for igual à atual
   */
  @Transactional
  public ChangePasswordResponse changePassword(String email, ChangePasswordRequestDTO request) {
    if (email == null || email.isBlank()) {
      throw new InvalidTokenException("Sessão inválida ou expirada.");
    }

    validatePasswordByteLength(
        request.currentPassword(), "A senha atual deve ter no máximo 72 bytes.");
    validatePasswordByteLength(
        request.newPassword(), "A nova senha deve ter no máximo 72 bytes.");

    if (!request.newPassword().equals(request.confirmNewPassword())) {
      throw new BusinessException("A confirmação da nova senha não confere.");
    }

    String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
    User user = userRepository
        .findByEmailAndIsActiveTrue(normalizedEmail)
        .orElseThrow(() -> new InvalidTokenException("Sessão inválida ou usuário inativo."));

    if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
      log.warn("Tentativa de alteração de senha recusada: senha atual incorreta.");
      throw new BusinessException("A senha atual informada está incorreta.");
    }

    if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
      throw new BusinessException("A nova senha deve ser diferente da senha atual.");
    }

    String encodedNewPassword = passwordEncoder.encode(request.newPassword());
    user.updatePasswordHash(encodedNewPassword);
    userRepository.saveAndFlush(user);

    String freshToken = jwtService.generateToken(user);
    long expiresIn = jwtService.getExpiration().toSeconds();
    log.info("Senha alterada com sucesso para a conta autenticada.");
    return new ChangePasswordResponse(
        "Senha alterada com sucesso.",
        user.getUpdatedAt(),
        freshToken,
        TOKEN_TYPE_BEARER,
        expiresIn);
  }

  private static void validatePasswordByteLength(String password, String message) {
    if (password == null
        || password.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
      log.warn(
          "Tentativa de alteração de senha recusada: senha excede o limite de bytes do BCrypt.");
      throw new BusinessException(message);
    }
  }
}
