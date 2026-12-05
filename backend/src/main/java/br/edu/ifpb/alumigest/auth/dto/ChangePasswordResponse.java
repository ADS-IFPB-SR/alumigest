package br.edu.ifpb.alumigest.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

/**
 * Resposta de confirmação após a alteração de senha do operador autenticado (US-49).
 *
 * @param message mensagem informativa de sucesso
 * @param updatedAt instante UTC da atualização da senha
 * @param token novo token JWT Bearer emitido após a rotação da senha
 * @param tokenType tipo do token emitido (sempre {@code Bearer})
 * @param expiresIn validade do novo token em segundos
 */
@Schema(description = "Confirmação de alteração de senha com renovação da sessão JWT")
public record ChangePasswordResponse(
    @Schema(description = "Mensagem de confirmação", example = "Senha alterada com sucesso.")
    String message,

    @Schema(
        description = "Instante UTC em que a senha foi atualizada",
        example = "2026-12-04T19:00:00Z")
    OffsetDateTime updatedAt,

    @Schema(description = "Novo token JWT Bearer para manter a sessão atual ativa")
    String token,

    @Schema(description = "Tipo do token de autenticação", example = "Bearer")
    String tokenType,

    @Schema(description = "Tempo de validade do novo token em segundos", example = "28800")
    long expiresIn
) {
}
