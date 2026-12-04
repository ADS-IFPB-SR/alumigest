package br.edu.ifpb.alumigest.auth.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("User [US-48.1 / US-49.1] - Entidade da conta do operador")
class UserTest {

  @Test
  @DisplayName("Deve criar conta ativa normalizando e-mail (trim + minúsculas) e nome")
  void shouldCreateActiveAccountWithNormalizedFields() {
    User user = new User("  Operador  ", "  Admin@AlumiGest.COM ", " $2a$10$hash ");

    assertThat(user.getName()).isEqualTo("Operador");
    assertThat(user.getEmail()).isEqualTo("admin@alumigest.com");
    assertThat(user.getPasswordHash()).isEqualTo("$2a$10$hash");
    assertThat(user.isActive()).isTrue();
  }

  @Test
  @DisplayName("Deve preencher timestamps no ciclo de vida e atualizar updatedAt")
  void shouldManageTimestamps() {
    User user = new User("Operador", "admin@alumigest.com", "$2a$10$hash");

    user.onCreate();
    assertThat(user.getCreatedAt()).isNotNull();
    assertThat(user.getUpdatedAt()).isEqualTo(user.getCreatedAt());

    var createdAt = user.getCreatedAt();
    user.onUpdate();
    assertThat(user.getCreatedAt()).isEqualTo(createdAt);
    assertThat(user.getUpdatedAt()).isAfterOrEqualTo(createdAt);
  }

  @Test
  @DisplayName("Deve normalizar e-mail nos callbacks @PrePersist e @PreUpdate")
  void shouldNormalizeEmailOnLifecycleCallbacks() {
    User user = new User("Operador", "admin@alumigest.com", "$2a$10$hash");

    ReflectionTestUtils.setField(user, "email", "  UPPER@AlumiGest.COM  ");
    user.onCreate();
    assertThat(user.getEmail()).isEqualTo("upper@alumigest.com");

    ReflectionTestUtils.setField(user, "email", "  UPDATED@AlumiGest.COM ");
    user.onUpdate();
    assertThat(user.getEmail()).isEqualTo("updated@alumigest.com");
  }

  @Test
  @DisplayName("Deve rejeitar nome, e-mail ou hash nulos/vazios")
  void shouldRejectBlankFields() {
    assertThatThrownBy(() -> new User(null, "a@b.com", "hash"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new User("Nome", " ", "hash"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new User("Nome", "a@b.com", ""))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("Deve comparar contas apenas por id persistido")
  void shouldCompareById() {
    User a = new User("A", "a@alumigest.com", "hash");
    User b = new User("B", "b@alumigest.com", "hash");
    UUID id = UUID.randomUUID();

    assertThat(a)
        .isNotNull()
        .isNotEqualTo(b);
    ReflectionTestUtils.setField(a, "id", id);
    ReflectionTestUtils.setField(b, "id", id);

    assertThat(a)
        .isEqualTo(b)
        .hasSameHashCodeAs(b);
  }

  @Test
  @DisplayName(
      "[Partição de Equivalência] Deve atualizar hash com trim e registrar updatedAt em UTC")
  void shouldUpdatePasswordHashWithTrimAndUtcTimestamp() {
    User user = new User("Operador", "admin@alumigest.com", "$2a$10$oldHashValue");
    OffsetDateTime beforeUpdate = OffsetDateTime.now(ZoneOffset.UTC);

    user.updatePasswordHash("  $2a$10$newHashValue  ");

    OffsetDateTime afterUpdate = OffsetDateTime.now(ZoneOffset.UTC);
    assertThat(user.getPasswordHash()).isEqualTo("$2a$10$newHashValue");
    assertThat(user.getUpdatedAt())
        .isNotNull()
        .isAfterOrEqualTo(beforeUpdate)
        .isBeforeOrEqualTo(afterUpdate);
    assertThat(user.getUpdatedAt().getOffset()).isEqualTo(ZoneOffset.UTC);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t\n"})
  @DisplayName(
      "[Partição de Equivalência] Deve rejeitar hash nulo/vazio e preservar o hash anterior")
  void shouldRejectBlankPasswordHashAndKeepPreviousHash(String invalidHash) {
    User user = new User("Operador", "admin@alumigest.com", "$2a$10$originalHash");

    assertThatThrownBy(() -> user.updatePasswordHash(invalidHash))
        .isInstanceOf(IllegalArgumentException.class);

    assertThat(user.getPasswordHash()).isEqualTo("$2a$10$originalHash");
  }

  @Test
  @DisplayName(
      "[Análise de Valor Limite] Deve avançar updatedAt monotonicamente em trocas sucessivas e"
          + " não retroceder no @PreUpdate")
  void shouldAdvanceUpdatedAtMonotonicallyWithoutRollbackOnPreUpdate() {
    User user = new User("Operador", "admin@alumigest.com", "$2a$10$hash1");
    user.onCreate();
    OffsetDateTime firstUpdatedAt = user.getUpdatedAt();

    user.updatePasswordHash("$2a$10$hash2");
    OffsetDateTime afterPasswordUpdate = user.getUpdatedAt();
    assertThat(afterPasswordUpdate).isAfter(firstUpdatedAt);

    user.onUpdate();
    assertThat(user.getUpdatedAt()).isAfterOrEqualTo(afterPasswordUpdate);
  }
}