package br.edu.ifpb.alumigest.settings.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

@DisplayName("Migration V29 [US-50.1] - Schema tb_company_settings, singleton e seed idempotente")
class CompanySettingsMigrationTest {

  private static final String MIGRATION = "db/migration/V29__create_company_settings_schema.sql";
  private static final String SINGLETON_UUID = "00000000-0000-0000-0000-000000000001";
  private static final String SEED_CNPJ = "11.222.333/0001-81";

  private static String readMigration() throws IOException {
    try (InputStream in = new ClassPathResource(MIGRATION).getInputStream()) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  @Test
  @DisplayName("Deve definir tb_company_settings com constraints singleton e seed CNPJ válido")
  void shouldDefineCompanySettingsSchema() throws IOException {
    String sql = readMigration();

    assertThat(sql)
        .contains("CREATE TABLE tb_company_settings")
        .contains("id UUID PRIMARY KEY")
        .contains("singleton_lock BOOLEAN NOT NULL DEFAULT TRUE")
        .contains("company_name VARCHAR(150) NOT NULL")
        .contains("trade_name VARCHAR(150) NOT NULL")
        .contains("cnpj VARCHAR(20) NOT NULL")
        .contains("state_registration VARCHAR(30)")
        .contains("phone VARCHAR(25) NOT NULL")
        .contains("email VARCHAR(150)")
        .contains("zip_code VARCHAR(12)")
        .contains("address VARCHAR(255) NOT NULL")
        .contains("city_state VARCHAR(100) NOT NULL")
        .contains("updated_at TIMESTAMP WITH TIME ZONE NOT NULL")
        .contains("CONSTRAINT uk_company_settings_singleton UNIQUE (singleton_lock)")
        .contains("CONSTRAINT ck_company_settings_singleton_true CHECK (singleton_lock = TRUE)")
        .contains(SINGLETON_UUID)
        .contains(SEED_CNPJ)
        .contains("WHERE NOT EXISTS");
  }

  @Test
  @DisplayName("Deve aplicar V29 via ScriptUtils, persistir seed inicial e suportar reexecução")
  void shouldApplyV29MigrationSeedAndSupportIdempotentReexecution() throws Exception {
    String jdbcUrl = "jdbc:h2:mem:v29_migration_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";
    String fullSql = readMigration();
    String seedInsertSql = fullSql.substring(fullSql.indexOf("INSERT INTO tb_company_settings"));

    try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
        Statement stmt = conn.createStatement()) {
      ScriptUtils.executeSqlScript(conn, new ClassPathResource(MIGRATION));

      try (PreparedStatement ps =
              conn.prepareStatement(
                  "SELECT id, singleton_lock, company_name, trade_name, cnpj, "
                      + "state_registration, phone, email, zip_code, address, city_state, "
                      + "updated_at FROM tb_company_settings");
          ResultSet rs = ps.executeQuery()) {
        assertThat(rs.next()).isTrue();
        assertThat(rs.getObject("id", UUID.class)).isEqualTo(UUID.fromString(SINGLETON_UUID));
        assertThat(rs.getBoolean("singleton_lock")).isTrue();
        assertThat(rs.getString("company_name")).isEqualTo("Alumiportas LTDA");
        assertThat(rs.getString("trade_name")).isEqualTo("Alumiportas Esquadrias e Vidros");
        assertThat(rs.getString("cnpj")).isEqualTo(SEED_CNPJ);
        assertThat(rs.getString("state_registration")).isEqualTo("Isento");
        assertThat(rs.getString("phone")).isEqualTo("(83) 99999-9999");
        assertThat(rs.getString("email")).isEqualTo("contato@alumiportas.com.br");
        assertThat(rs.getString("zip_code")).isEqualTo("58800-000");
        assertThat(rs.getString("address")).isEqualTo("Rua Principal, 100 - Centro");
        assertThat(rs.getString("city_state")).isEqualTo("Sousa - PB");
        assertThat(rs.getObject("updated_at")).isNotNull();
        assertThat(rs.next()).isFalse();
      }

      stmt.executeUpdate(
          "UPDATE tb_company_settings SET company_name = 'Alumiportas Customizada LTDA'");

      ScriptUtils.executeSqlScript(
          conn, new ByteArrayResource(seedInsertSql.getBytes(StandardCharsets.UTF_8)));

      try (ResultSet countRs =
          stmt.executeQuery("SELECT COUNT(*), MAX(company_name) FROM tb_company_settings")) {
        assertThat(countRs.next()).isTrue();
        assertThat(countRs.getInt(1)).isEqualTo(1);
        assertThat(countRs.getString(2)).isEqualTo("Alumiportas Customizada LTDA");
      }
    }
  }

  @Test
  @DisplayName("Deve impor constraints uk_company_settings_singleton e ck_company_settings_true")
  void shouldEnforceSingletonUniqueAndCheckConstraints() throws Exception {
    String jdbcUrl = "jdbc:h2:mem:v29_constraints_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";

    try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
        Statement stmt = conn.createStatement()) {
      ScriptUtils.executeSqlScript(conn, new ClassPathResource(MIGRATION));

      String duplicateTrueInsert =
          "INSERT INTO tb_company_settings "
              + "(id, singleton_lock, company_name, trade_name, cnpj, phone, address, city_state) "
              + "VALUES ('"
              + UUID.randomUUID()
              + "', TRUE, 'Outra LTDA', 'Outra', '"
              + SEED_CNPJ
              + "', '(83) 98888-7777', 'Rua B, 10', 'Sousa - PB')";

      assertThatThrownBy(() -> stmt.executeUpdate(duplicateTrueInsert))
          .isInstanceOf(SQLException.class);

      String falseLockInsert =
          "INSERT INTO tb_company_settings "
              + "(id, singleton_lock, company_name, trade_name, cnpj, phone, address, city_state) "
              + "VALUES ('"
              + UUID.randomUUID()
              + "', FALSE, 'Bypass LTDA', 'Bypass', '"
              + SEED_CNPJ
              + "', '(83) 98888-7777', 'Rua C, 20', 'Sousa - PB')";

      assertThatThrownBy(() -> stmt.executeUpdate(falseLockInsert))
          .isInstanceOf(SQLException.class);

      assertThatThrownBy(
              () -> stmt.executeUpdate("UPDATE tb_company_settings SET singleton_lock = FALSE"))
          .isInstanceOf(SQLException.class);
    }
  }
}
