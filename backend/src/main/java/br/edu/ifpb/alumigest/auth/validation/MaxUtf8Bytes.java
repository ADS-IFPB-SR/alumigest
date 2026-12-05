package br.edu.ifpb.alumigest.auth.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Valida que o tamanho em bytes UTF-8 de uma string não excede o limite configurado.
 *
 * <p>Usada especialmente para respeitar o limite máximo de 72 bytes do algoritmo BCrypt antes de
 * invocar o {@code PasswordEncoder}, evitando falhas com caracteres acentuados ou emojis.
 */
@Documented
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxUtf8BytesValidator.class)
public @interface MaxUtf8Bytes {

  /**
   * Quantidade máxima permitida de bytes na codificação UTF-8.
   *
   * @return limite máximo em bytes (padrão 72)
   */
  int max() default 72;

  /**
   * Mensagem de erro retornada quando o valor ultrapassa o limite em bytes UTF-8.
   *
   * @return mensagem de validação
   */
  String message() default "O valor informado excede o limite máximo de 72 bytes";

  /**
   * Grupos de validação Bean Validation.
   *
   * @return grupos associados à restrição
   */
  Class<?>[] groups() default {};

  /**
   * Metadados adicionais da restrição Bean Validation.
   *
   * @return payloads associados à restrição
   */
  Class<? extends Payload>[] payload() default {};
}
