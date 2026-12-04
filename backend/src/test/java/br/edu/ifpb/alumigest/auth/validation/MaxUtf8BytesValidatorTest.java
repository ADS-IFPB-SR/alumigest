package br.edu.ifpb.alumigest.auth.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("MaxUtf8BytesValidator [US-48.2] - Validação de limite em bytes UTF-8")
class MaxUtf8BytesValidatorTest {

  private MaxUtf8BytesValidator validator;

  @BeforeEach
  void setUp() {
    MaxUtf8Bytes annotation = mock(MaxUtf8Bytes.class);
    when(annotation.max()).thenReturn(72);
    validator = new MaxUtf8BytesValidator();
    validator.initialize(annotation);
  }

  private static Stream<Arguments> utf8BoundaryValues() {
    return Stream.of(
        Arguments.of("nulo (delegado ao @NotBlank)", null, true),
        Arguments.of("vazio (0 bytes)", "", true),
        Arguments.of("72 caracteres ASCII (72 bytes)", "a".repeat(72), true),
        Arguments.of("36 caracteres acentuados (72 bytes UTF-8)", "á".repeat(36), true),
        Arguments.of("73 caracteres ASCII (73 bytes)", "a".repeat(73), false),
        Arguments.of("72 caracteres com 1 acento (73 bytes UTF-8)", "a".repeat(71) + "á", false),
        Arguments.of("40 caracteres acentuados (80 bytes UTF-8)", "á".repeat(40), false),
        Arguments.of("19 emojis de 4 bytes (76 bytes UTF-8)", "🔑".repeat(19), false));
  }

  @ParameterizedTest(name = "{0} -> válido={2}")
  @MethodSource("utf8BoundaryValues")
  @DisplayName("[Análise de Valor Limite] Deve validar comprimento em bytes UTF-8 (limite 72)")
  void shouldValidateUtf8ByteLength(String scenario, String value, boolean expectedValid) {
    assertThat(validator.isValid(value, null)).isEqualTo(expectedValid);
  }
}
