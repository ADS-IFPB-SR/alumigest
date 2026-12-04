package br.edu.ifpb.alumigest.auth.security;

import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.dto.AuthUserResponse;
import java.security.Principal;
import java.util.Objects;
import java.util.UUID;

/**
 * Principal imutável do operador autenticado pelo filtro JWT (US-48.2).
 *
 * <p>Mantém os dados públicos carregados pelo {@link JwtAuthenticationFilter} para evitar consultas
 * duplicadas em endpoints como {@code GET /api/v1/auth/me}, preservando {@link #getName()} como o
 * e-mail normalizado para total compatibilidade com o Spring Security.
 *
 * @param id identificador único da conta
 * @param displayName nome de exibição do operador
 * @param email e-mail normalizado do operador
 */
public record AuthenticatedOperator(UUID id, String displayName, String email)
    implements Principal {

  /**
   * Cria um {@link AuthenticatedOperator} a partir da entidade {@link User}.
   *
   * @param user conta ativa do operador
   * @return principal imutável sem dados sensíveis
   */
  public static AuthenticatedOperator from(User user) {
    Objects.requireNonNull(user, "O usuário autenticado não pode ser nulo.");
    return new AuthenticatedOperator(user.getId(), user.getName(), user.getEmail());
  }

  /**
   * Converte este principal para o DTO público {@link AuthUserResponse}.
   *
   * @return resposta pública sem dados sensíveis
   */
  public AuthUserResponse toResponse() {
    return new AuthUserResponse(id, displayName, email);
  }

  @Override
  public String getName() {
    return email;
  }
}
