package br.edu.ifpb.alumigest.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resposta de confirmação após a alteração de senha do operador autenticado (US-49).
 *
 * @param message mensagem informativa de sucesso
 */
@Schema(description = "Confirmação de alteração de senha")
public record ChangePasswordResponse(
    @Schema(description = "Mensagem de confirmação", example = "Senha alterada com sucesso.")
    String message
) {
}
