package br.edu.ifpb.alumigest.auth.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ChangePasswordRequestDTOTest {

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUpValidator() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void tearDownValidator() {
    if (validatorFactory != null) {
      validatorFactory.close();
    }
  }

  // --- Análise de Valor Limite (AVL): newPassword e confirmNewPassword [8..72] ---

  @ParameterizedTest(name = "AVL tamanho válido da nova senha: {0} caracteres")
  @ValueSource(ints = {8, 9, 32, 71, 72})
  @DisplayName("AVL: deve aceitar nova senha e confirmação nos limites válidos (8 a 72 caracteres)")
  void shouldAcceptNewPasswordWithinValidBoundaries(int length) {
    String validPassword = "a".repeat(length);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", validPassword, validPassword);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(violations.isEmpty());
  }

  @ParameterizedTest(name = "AVL tamanho inválido da nova senha: {0} caracteres")
  @ValueSource(ints = {1, 7, 73, 100})
  @DisplayName("AVL: deve rejeitar nova senha fora dos limites (< 8 ou > 72 caracteres)")
  void shouldRejectNewPasswordOutsideBoundaries(int length) {
    String invalidPassword = "a".repeat(length);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", invalidPassword, invalidPassword);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertFalse(violations.isEmpty());
    assertTrue(hasViolationForProperty(violations, "newPassword"));
    assertTrue(hasViolationForProperty(violations, "confirmNewPassword"));
  }

  // --- Análise de Valor Limite (AVL): currentPassword [1..72] ---

  @ParameterizedTest(name = "AVL tamanho válido da senha atual: {0} caracteres")
  @ValueSource(ints = {1, 8, 72})
  @DisplayName("AVL: deve aceitar currentPassword entre 1 e 72 caracteres")
  void shouldAcceptCurrentPasswordWithinValidBoundaries(int length) {
    String current = "c".repeat(length);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        current, "NovaSenha@2026", "NovaSenha@2026");

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(violations.isEmpty());
  }

  @Test
  @DisplayName("AVL: deve rejeitar currentPassword com 73 caracteres (acima do limite BCrypt)")
  void shouldRejectCurrentPasswordAbove72Characters() {
    String oversizedCurrent = "c".repeat(73);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        oversizedCurrent, "NovaSenha@2026", "NovaSenha@2026");

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertEquals(1, violations.size());
    assertTrue(hasViolationForProperty(violations, "currentPassword"));
  }

  // --- Análise de Valor Limite (AVL): limite de 72 bytes UTF-8 (multi-byte / acentos) ---

  @Test
  @DisplayName(
      "AVL UTF-8: deve aceitar senhas com 36 caracteres acentuados (exatamente 72 bytes UTF-8)")
  void shouldAcceptMultiBytePasswordsAtExact72Utf8Bytes() {
    String exact72Bytes = "á".repeat(36);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        exact72Bytes, exact72Bytes, exact72Bytes);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(violations.isEmpty());
  }

  @Test
  @DisplayName(
      "AVL UTF-8: deve rejeitar nova senha e confirmação com 40 acentos (80 bytes UTF-8)")
  void shouldRejectMultiByteNewPasswordExceeding72Utf8Bytes() {
    String multiByte80Bytes = "á".repeat(40);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", multiByte80Bytes, multiByte80Bytes);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertEquals(2, violations.size());
    assertTrue(hasViolationForProperty(violations, "newPassword"));
    assertTrue(hasViolationForProperty(violations, "confirmNewPassword"));
  }

  @Test
  @DisplayName(
      "AVL UTF-8: deve rejeitar currentPassword com 40 acentos (80 bytes UTF-8)")
  void shouldRejectMultiByteCurrentPasswordExceeding72Utf8Bytes() {
    String multiByte80Bytes = "á".repeat(40);
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        multiByte80Bytes, "NovaSenha@2026", "NovaSenha@2026");

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertEquals(1, violations.size());
    assertTrue(hasViolationForProperty(violations, "currentPassword"));
  }

  @Test
  @DisplayName(
      "AVL UTF-8: deve rejeitar senha com 72 caracteres contendo 1 acento (73 bytes UTF-8)")
  void shouldReject72CharsPasswordWith73Utf8Bytes() {
    String seventyThreeBytes = "a".repeat(71) + "á";
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        seventyThreeBytes, seventyThreeBytes, seventyThreeBytes);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertEquals(3, violations.size());
    assertTrue(hasViolationForProperty(violations, "currentPassword"));
    assertTrue(hasViolationForProperty(violations, "newPassword"));
    assertTrue(hasViolationForProperty(violations, "confirmNewPassword"));
  }

  // --- Particionamento em Classes de Equivalência (PCE): campos em branco/nulos ---

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t", "\n"})
  @DisplayName("PCE: deve rejeitar currentPassword nulo, vazio ou apenas espaços")
  void shouldRejectBlankCurrentPassword(String blankValue) {
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        blankValue, "NovaSenha@2026", "NovaSenha@2026");

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(hasViolationForProperty(violations, "currentPassword"));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"        ", "\t\t\t\t\t\t\t\t"})
  @DisplayName("PCE: deve rejeitar newPassword nulo, vazio ou só espaços (mesmo com >= 8 chars)")
  void shouldRejectBlankNewPassword(String blankValue) {
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", blankValue, "NovaSenha@2026");

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(hasViolationForProperty(violations, "newPassword"));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"        ", "\n\n\n\n\n\n\n\n"})
  @DisplayName("PCE: deve rejeitar confirmNewPassword nulo, vazio ou só espaços")
  void shouldRejectBlankConfirmNewPassword(String blankValue) {
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", "NovaSenha@2026", blankValue);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertTrue(hasViolationForProperty(violations, "confirmNewPassword"));
  }

  // --- Tabela de Decisão / Error Guessing: validação cruzada de confirmação ---

  @ParameterizedTest
  @CsvSource({
      "NovaSenha@2026, OutraSenha@2026",
      "NovaSenha@2026, novasenha@2026",
      "'NovaSenha@2026 ', NovaSenha@2026",
      "' NovaSenha@2026', NovaSenha@2026"
  })
  @DisplayName("Error Guessing: deve rejeitar confirmação divergente (case-sensitive e espaços)")
  void shouldRejectDivergentConfirmation(String newPassword, String confirmNewPassword) {
    ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", newPassword, confirmNewPassword);

    Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(dto);

    assertFalse(dto.isNewPasswordConfirmed());
    assertTrue(hasViolationForProperty(violations, "newPasswordConfirmed"));
  }

  @Test
  @DisplayName("Invariante @AssertTrue: não deve duplicar erro quando campos forem nulos")
  void shouldReturnTrueForConfirmationCheckWhenEitherFieldIsNull() {
    ChangePasswordRequestDTO nullNew = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", null, "NovaSenha@2026");
    ChangePasswordRequestDTO nullConfirm = new ChangePasswordRequestDTO(
        "SenhaAtual@2026", "NovaSenha@2026", null);

    assertTrue(nullNew.isNewPasswordConfirmed());
    assertTrue(nullConfirm.isNewPasswordConfirmed());
  }

  private static boolean hasViolationForProperty(
      Set<ConstraintViolation<ChangePasswordRequestDTO>> violations, String propertyName) {
    return violations.stream()
        .anyMatch(v -> propertyName.equals(v.getPropertyPath().toString()));
  }
}
