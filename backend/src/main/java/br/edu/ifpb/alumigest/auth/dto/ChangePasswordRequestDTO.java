package br.edu.ifpb.alumigest.auth.dto;

import br.edu.ifpb.alumigest.auth.validation.MaxUtf8Bytes;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload para alteração da senha do operador autenticado (US-49).
 *
 * @param currentPassword senha atual vigente em texto puro (jamais logada)
 * @param newPassword nova senha desejada (mínimo 8 caracteres e máximo 72 bytes UTF-8)
 * @param confirmNewPassword confirmação da nova senha
 */
@Schema(description = "Dados para alteração da senha da conta autenticada")
public record ChangePasswordRequestDTO(
    @Schema(description = "Senha atual vigente do operador", example = "AlumiGest@2026")
    @NotBlank(message = "A senha atual é obrigatória")
    @MaxUtf8Bytes(max = 72, message = "A senha atual deve ter no máximo 72 bytes")
    String currentPassword,

    @Schema(description = "Nova senha desejada (mínimo 8 caracteres)", example = "NovaSenha@2026")
    @NotBlank(message = "A nova senha é obrigatória")
    @Size(min = 8, message = "A nova senha deve ter no mínimo 8 caracteres")
    @MaxUtf8Bytes(max = 72, message = "A nova senha deve ter no máximo 72 bytes")
    String newPassword,

    @Schema(description = "Confirmação da nova senha", example = "NovaSenha@2026")
    @NotBlank(message = "A confirmação da nova senha é obrigatória")
    @Size(min = 8, message = "A confirmação da nova senha deve ter no mínimo 8 caracteres")
    @MaxUtf8Bytes(
        max = 72,
        message = "A confirmação da nova senha deve ter no máximo 72 bytes")
    String confirmNewPassword
) {

  /**
   * Valida se a confirmação corresponde exatamente à nova senha informada.
   *
   * @return {@code true} se os campos coincidirem ou se algum estiver nulo (tratado por
   *     {@code @NotBlank})
   */
  @JsonIgnore
  @AssertTrue(message = "A confirmação da nova senha não confere")
  public boolean isNewPasswordConfirmed() {
    if (newPassword == null || confirmNewPassword == null) {
      return true;
    }
    return newPassword.equals(confirmNewPassword);
  }
}
