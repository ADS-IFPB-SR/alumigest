package br.edu.ifpb.alumigest.auth.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.openapi.public-access=false")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Segurança OpenAPI [US-48.2] - Restrição por propriedade app.openapi.public-access")
class OpenApiSecurityRestrictionIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @ParameterizedTest(name = "GET {0} deve retornar 401")
  @ValueSource(strings = {"/v3/api-docs", "/swagger-ui.html", "/swagger-ui/index.html"})
  @DisplayName(
      "[Segurança] Deve exigir autenticação (401) nos endpoints OpenAPI/Swagger quando"
          + " app.openapi.public-access=false")
  void shouldRequireAuthenticationForOpenApiEndpointsWhenPublicAccessDisabled(String path)
      throws Exception {
    mockMvc.perform(get(path))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.error").value("Unauthorized"));
  }

  @Test
  @DisplayName(
      "[Regressão] Deve manter /api/v1/health público mesmo quando OpenAPI estiver restrito")
  void shouldKeepHealthEndpointPublicWhenOpenApiIsRestricted() throws Exception {
    mockMvc.perform(get("/api/v1/health"))
        .andExpect(status().isOk());
  }
}
