package br.edu.ifpb.alumigest.auth.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.nio.charset.StandardCharsets;

/**
 * Implementação do validador {@link MaxUtf8Bytes} baseado no comprimento em bytes UTF-8.
 */
public class MaxUtf8BytesValidator implements ConstraintValidator<MaxUtf8Bytes, String> {

  private int maxBytes;

  @Override
  public void initialize(MaxUtf8Bytes constraintAnnotation) {
    this.maxBytes = constraintAnnotation.max();
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }
    return value.getBytes(StandardCharsets.UTF_8).length <= maxBytes;
  }
}
