package br.edu.ifpb.alumigest.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.ifpb.alumigest.auth.config.JwtProperties;
import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.dto.ChangePasswordRequestDTO;
import br.edu.ifpb.alumigest.auth.dto.LoginRequest;
import br.edu.ifpb.alumigest.auth.exception.InvalidCredentialsException;
import br.edu.ifpb.alumigest.auth.repository.UserRepository;
import br.edu.ifpb.alumigest.auth.service.AuthService;
import br.edu.ifpb.alumigest.auth.service.JwtService;
import br.edu.ifpb.alumigest.common.exception.BusinessException;
import br.edu.ifpb.alumigest.settings.dto.CompanySettingsRequestDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("Segurança e Endpoints /api/v1/auth [US-48.2] - Integração Spring Security 6")
class AuthSecurityIntegrationTest {

  private static final String LOGIN_URL = "/api/v1/auth/login";
  private static final String ME_URL = "/api/v1/auth/me";
  private static final String PASSWORD_URL = "/api/v1/auth/password";
  private static final String COMPANY_SETTINGS_URL = "/api/v1/settings/company";
  private static final String TEST_EMAIL = "operador.teste@alumigest.com";
  private static final String TEST_PASSWORD = "AlumiGest@Test2026";
  private static final String INACTIVE_EMAIL = "inativo.teste@alumigest.com";

  private final MockMvc mockMvc;
  private final ObjectMapper objectMapper;
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtProperties jwtProperties;
  private final AuthService authService;

  private User activeUser;

  @Autowired
  AuthSecurityIntegrationTest(
      MockMvc mockMvc,
      ObjectMapper objectMapper,
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtProperties jwtProperties,
      AuthService authService) {
    this.mockMvc = mockMvc;
    this.objectMapper = objectMapper;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtProperties = jwtProperties;
    this.authService = authService;
  }

  @BeforeEach
  void setUpUsers() {
    activeUser = userRepository.save(
        new User("Operador Teste", TEST_EMAIL, passwordEncoder.encode(TEST_PASSWORD)));

    User inactiveUser = new User(
        "Operador Inativo", INACTIVE_EMAIL, passwordEncoder.encode(TEST_PASSWORD));
    ReflectionTestUtils.setField(inactiveUser, "isActive", false);
    userRepository.save(inactiveUser);
  }

  private String performLoginAndExtractToken() throws Exception {
    MvcResult result = mockMvc.perform(post(LOGIN_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                new LoginRequest(TEST_EMAIL, TEST_PASSWORD))))
        .andExpect(status().isOk())
        .andReturn();
    JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
    return json.get("token").asText();
  }

  @Nested
  @DisplayName("POST /api/v1/auth/login")
  class LoginEndpointTests {

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve autenticar com sucesso, retornar JWT + dados"
            + " públicos do operador e manter sessão stateless")
    void shouldLoginAndReturnJwtWithoutHttpSession() throws Exception {
      MvcResult result = mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest("OPERADOR.TESTE@AlumiGest.com", TEST_PASSWORD))))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").isNotEmpty())
          .andExpect(jsonPath("$.tokenType").value("Bearer"))
          .andExpect(jsonPath("$.expiresIn").value(jwtProperties.getExpiration().toSeconds()))
          .andExpect(jsonPath("$.user.id").value(activeUser.getId().toString()))
          .andExpect(jsonPath("$.user.name").value("Operador Teste"))
          .andExpect(jsonPath("$.user.email").value(TEST_EMAIL))
          .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
          .andReturn();

      assertThat(result.getRequest().getSession(false)).isNull();
    }

    private static Stream<Arguments> invalidCredentialsPayloads() {
      return Stream.of(
          Arguments.of("senha incorreta", new LoginRequest(TEST_EMAIL, "SenhaIncorreta")),
          Arguments.of("e-mail desconhecido",
              new LoginRequest("naoexiste@alumigest.com", TEST_PASSWORD)),
          Arguments.of("conta inativa", new LoginRequest(INACTIVE_EMAIL, TEST_PASSWORD)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCredentialsPayloads")
    @DisplayName(
        "[Tabela de Decisão] Deve retornar 401 uniforme para senha incorreta, e-mail"
            + " desconhecido e conta inativa")
    void shouldReturnUniform401ForInvalidCredentials(String scenario, LoginRequest payload)
        throws Exception {
      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(payload)))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.error").value("Unauthorized"))
          .andExpect(jsonPath("$.message").value("E-mail ou senha inválidos"))
          .andExpect(jsonPath("$.path").value(LOGIN_URL));
    }

    @Test
    @DisplayName(
        "[Análise de Valor Limite] Deve retornar 400 Bad Request para e-mail inválido ou"
            + " campos obrigatórios em branco")
    void shouldReturn400ForInvalidPayload() throws Exception {
      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(new LoginRequest("email-invalido", ""))))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.validationErrors").isArray());
    }

    private static Stream<Arguments> oversizedPasswordPayloads() {
      return Stream.of(
          Arguments.of("73 caracteres ASCII (73 bytes)", "A".repeat(73)),
          Arguments.of("40 caracteres acentuados (80 bytes UTF-8)", "á".repeat(40)),
          Arguments.of("72 caracteres com 1 acento (73 bytes UTF-8)", "a".repeat(71) + "á"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("oversizedPasswordPayloads")
    @DisplayName(
        "[Análise de Valor Limite] Deve retornar 400 Bad Request para senha acima de 72 bytes"
            + " UTF-8 (limite BCrypt)")
    void shouldReturn400WhenPasswordExceeds72Utf8Bytes(String scenario, String oversizedPassword)
        throws Exception {
      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest(TEST_EMAIL, oversizedPassword))))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.validationErrors[?(@.field == 'password')]").isNotEmpty());
    }

    @Test
    @DisplayName(
        "[Defesa em Profundidade] Chamada direta a AuthService.login com senha multi-byte acima"
            + " de 72 bytes deve lançar InvalidCredentialsException sem IllegalArgumentException")
    void shouldRejectDirectServiceLoginWithMultiBytePasswordOver72Bytes() {
      LoginRequest multiByteRequest = new LoginRequest(TEST_EMAIL, "á".repeat(40));

      assertThatThrownBy(() -> authService.login(multiByteRequest))
          .isInstanceOf(InvalidCredentialsException.class)
          .hasMessage("E-mail ou senha inválidos");
    }

    @Test
    @DisplayName(
        "[Análise de Valor Limite] Deve retornar 400 Bad Request para e-mail com 151 caracteres")
    void shouldReturn400WhenEmailExceeds150Characters() throws Exception {
      String oversizedEmail =
          "a".repeat(60) + "@" + "b".repeat(60) + "." + "c".repeat(25) + ".com";
      assertThat(oversizedEmail).hasSize(151);

      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest(oversizedEmail, TEST_PASSWORD))))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.validationErrors[?(@.field == 'email')]").isNotEmpty());
    }
  }

  @Nested
  @DisplayName("GET /api/v1/auth/me e proteção de rotas")
  class ProtectedRoutesTests {

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve retornar 200 com dados do operador em /api/v1/auth/me"
            + " quando token Bearer for válido")
    void shouldReturnCurrentUserWithValidBearerToken() throws Exception {
      String token = performLoginAndExtractToken();

      MvcResult result = mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(activeUser.getId().toString()))
          .andExpect(jsonPath("$.name").value("Operador Teste"))
          .andExpect(jsonPath("$.email").value(TEST_EMAIL))
          .andExpect(jsonPath("$.passwordHash").doesNotExist())
          .andReturn();

      assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve retornar 401 JSON em /api/v1/auth/me sem token, com token"
            + " malformado ou com token expirado")
    void shouldReturn401OnMeWithoutOrWithInvalidToken() throws Exception {
      mockMvc.perform(get(ME_URL))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.error").value("Unauthorized"))
          .andExpect(jsonPath("$.path").value(ME_URL));

      mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer token.malformado.invalido"))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.message").value("Token JWT inválido ou expirado."));

      JwtProperties pastProps = new JwtProperties();
      pastProps.setSecret(jwtProperties.getSecret());
      pastProps.setExpiration(Duration.ofSeconds(1));
      JwtService pastService = new JwtService(
          pastProps, Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC));
      String expiredToken = pastService.generateToken(activeUser);

      mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.message").value("Token JWT inválido ou expirado."));
    }

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve bloquear rota de negócio sem JWT (401) e incluir"
            + " headers CORS para origem permitida")
    void shouldProtectBusinessRoutesAndPreserveCorsHeaders() throws Exception {
      mockMvc.perform(get("/api/v1/catalog/aluminum-profiles")
              .header(HttpHeaders.ORIGIN, "http://localhost:5173"))
          .andExpect(status().isUnauthorized())
          .andExpect(header().string(
              HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
          .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve liberar rotas públicas (health, preflight OPTIONS e"
            + " OpenAPI com bearerAuth)")
    void shouldPermitPublicRoutesAndExposeOpenApiBearerAuth() throws Exception {
      mockMvc.perform(get("/api/v1/health"))
          .andExpect(status().isOk());

      mockMvc.perform(get("/logo-alumiportas.png"))
          .andExpect(status().isOk());

      mockMvc.perform(options(LOGIN_URL)
              .header(HttpHeaders.ORIGIN, "http://localhost:5173")
              .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
          .andExpect(status().isOk())
          .andExpect(header().string(
              HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));

      mockMvc.perform(get("/v3/api-docs"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
          .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
          .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
          .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.security").isArray())
          .andExpect(jsonPath("$.paths['/api/v1/auth/login'].post.security").isEmpty())
          .andExpect(jsonPath("$.paths['/api/v1/health'].get.security").isArray())
          .andExpect(jsonPath("$.paths['/api/v1/health'].get.security").isEmpty());
    }

    @Test
    @DisplayName(
        "[Partição de Equivalência] Não deve retornar 401 Unauthorized em requisição anônima"
            + " para /error")
    void shouldPermitErrorEndpointAnonymously() throws Exception {
      mockMvc.perform(get("/error"))
          .andExpect(status().is(not(401)));
    }
  }

  @Nested
  @DisplayName("PUT /api/v1/auth/password [US-49.1]")
  class ChangePasswordEndpointTests {

    private static final String NEW_PASSWORD = "NovaSenha@Test2026";

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve alterar a senha (200), revogar JWT antigo (401),"
            + " retornar novo JWT válido (200), invalidar senha antiga (401) e autenticar com a"
            + " nova (200)")
    void shouldChangePasswordAndSwapValidCredentials() throws Exception {
      String oldToken = performLoginAndExtractToken();
      String previousHash = activeUser.getPasswordHash();
      OffsetDateTime beforeChangeUpdatedAt = activeUser.getUpdatedAt();

      ChangePasswordRequestDTO payload = new ChangePasswordRequestDTO(
          TEST_PASSWORD, NEW_PASSWORD, NEW_PASSWORD);

      MvcResult result = mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(payload)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.message").value("Senha alterada com sucesso."))
          .andExpect(jsonPath("$.updatedAt").isNotEmpty())
          .andExpect(jsonPath("$.token").isNotEmpty())
          .andExpect(jsonPath("$.tokenType").value("Bearer"))
          .andExpect(jsonPath("$.expiresIn").value(jwtProperties.getExpiration().toSeconds()))
          .andReturn();

      assertThat(result.getRequest().getSession(false)).isNull();
      JsonNode changeBody = objectMapper.readTree(result.getResponse().getContentAsString());
      String rotatedToken = changeBody.get("token").asText();

      User updated = userRepository.findByEmailAndIsActiveTrue(TEST_EMAIL)
          .orElseThrow();
      assertThat(updated.getPasswordHash()).isNotEqualTo(previousHash);
      assertThat(passwordEncoder.matches(NEW_PASSWORD, updated.getPasswordHash())).isTrue();
      assertThat(updated.getUpdatedAt()).isNotNull().isAfter(beforeChangeUpdatedAt);

      // Revogação imediata: JWT emitido antes da troca de senha deve retornar 401
      mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + oldToken))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.message").value("Token JWT inválido ou expirado."));

      // Sessão atual continua ativa utilizando o novo JWT retornado
      mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + rotatedToken))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.email").value(TEST_EMAIL));

      // CA-2: senha antiga deixa de autenticar
      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest(TEST_EMAIL, TEST_PASSWORD))))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));

      // CA-2: nova senha passa a autenticar normalmente
      MvcResult newLoginResult = mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest(TEST_EMAIL, NEW_PASSWORD))))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").isNotEmpty())
          .andReturn();

      String reloginToken = objectMapper
          .readTree(newLoginResult.getResponse().getContentAsString())
          .get("token")
          .asText();
      mockMvc.perform(get(ME_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + reloginToken))
          .andExpect(status().isOk());
    }

    @Test
    @DisplayName(
        "[Análise de Valor Limite] Deve aceitar nova senha nos limites exatos de 8 e 72"
            + " caracteres e rotacionar o token entre alterações sucessivas")
    void shouldAcceptNewPasswordAtExactBoundaries8And72() throws Exception {
      String firstToken = performLoginAndExtractToken();
      String minValidPassword = "A".repeat(8);
      String maxValidPassword = "B".repeat(72);

      MvcResult firstChange = mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstToken)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new ChangePasswordRequestDTO(
                      TEST_PASSWORD, minValidPassword, minValidPassword))))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").isNotEmpty())
          .andReturn();

      String rotatedToken = objectMapper
          .readTree(firstChange.getResponse().getContentAsString())
          .get("token")
          .asText();

      // Token antigo não pode ser reutilizado na segunda alteração
      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + firstToken)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new ChangePasswordRequestDTO(
                      minValidPassword, maxValidPassword, maxValidPassword))))
          .andExpect(status().isUnauthorized());

      // Novo token permite a segunda alteração normalmente
      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + rotatedToken)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new ChangePasswordRequestDTO(
                      minValidPassword, maxValidPassword, maxValidPassword))))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar senha atual incorreta (400/422) e preservar a"
            + " senha vigente (CA-1)")
    void shouldRejectIncorrectCurrentPasswordAndKeepOldPasswordWorking() throws Exception {
      String token = performLoginAndExtractToken();
      ChangePasswordRequestDTO payload = new ChangePasswordRequestDTO(
          "SenhaAtualIncorreta@99", NEW_PASSWORD, NEW_PASSWORD);

      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(payload)))
          .andExpect(status().is(anyOf(is(400), is(422))))
          .andExpect(jsonPath("$.message").value("A senha atual informada está incorreta."))
          .andExpect(jsonPath("$.path").value(PASSWORD_URL));

      // CA-1: senha atual continua autenticando normalmente
      mockMvc.perform(post(LOGIN_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(
                  new LoginRequest(TEST_EMAIL, TEST_PASSWORD))))
          .andExpect(status().isOk());
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve rejeitar nova senha igual à senha atual vigente"
            + " (400/422)")
    void shouldRejectWhenNewPasswordEqualsCurrentPassword() throws Exception {
      String token = performLoginAndExtractToken();
      ChangePasswordRequestDTO payload = new ChangePasswordRequestDTO(
          TEST_PASSWORD, TEST_PASSWORD, TEST_PASSWORD);

      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(payload)))
          .andExpect(status().is(anyOf(is(400), is(422))))
          .andExpect(jsonPath("$.message")
              .value("A nova senha deve ser diferente da senha atual."))
          .andExpect(jsonPath("$.path").value(PASSWORD_URL));
    }

    private static Stream<Arguments> invalidPasswordPayloads() {
      String multiByte80 = "á".repeat(40);
      return Stream.of(
          Arguments.of(
              "AVL: nova senha com 7 caracteres (abaixo do mínimo 8)",
              new ChangePasswordRequestDTO(TEST_PASSWORD, "1234567", "1234567")),
          Arguments.of(
              "AVL: nova senha com 73 caracteres (acima do limite BCrypt 72)",
              new ChangePasswordRequestDTO(TEST_PASSWORD, "A".repeat(73), "A".repeat(73))),
          Arguments.of(
              "AVL UTF-8: nova senha com 40 acentos (80 bytes UTF-8)",
              new ChangePasswordRequestDTO(TEST_PASSWORD, multiByte80, multiByte80)),
          Arguments.of(
              "AVL: senha atual com 73 caracteres",
              new ChangePasswordRequestDTO("C".repeat(73), NEW_PASSWORD, NEW_PASSWORD)),
          Arguments.of(
              "AVL UTF-8: senha atual com 40 acentos (80 bytes UTF-8)",
              new ChangePasswordRequestDTO(multiByte80, NEW_PASSWORD, NEW_PASSWORD)),
          Arguments.of(
              "PCE: campos obrigatórios em branco",
              new ChangePasswordRequestDTO("", "   ", "")),
          Arguments.of(
              "Tabela de Decisão: confirmação divergente da nova senha",
              new ChangePasswordRequestDTO(TEST_PASSWORD, NEW_PASSWORD, "OutraSenha@2026")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPasswordPayloads")
    @DisplayName(
        "[AVL / PCE] Deve retornar 400 Bad Request para payloads com senha fraca,"
            + " excedente em bytes UTF-8, em branco ou confirmação divergente")
    void shouldReturn400ForInvalidChangePasswordPayload(
        String scenario, ChangePasswordRequestDTO payload) throws Exception {
      String token = performLoginAndExtractToken();

      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
              .contentType(MediaType.APPLICATION_JSON)
              .content(objectMapper.writeValueAsString(payload)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.status").value(400))
          .andExpect(jsonPath("$.validationErrors").isArray());
    }

    @Test
    @DisplayName(
        "[Defesa em Profundidade] Chamada direta a AuthService.changePassword com senha"
            + " multi-byte > 72 bytes deve lançar BusinessException (422) sem"
            + " IllegalArgumentException")
    void shouldRejectDirectServiceChangePasswordWithMultiBytePasswordOver72Bytes() {
      String multiByte80 = "á".repeat(40);
      ChangePasswordRequestDTO oversizedNew =
          new ChangePasswordRequestDTO(TEST_PASSWORD, multiByte80, multiByte80);
      ChangePasswordRequestDTO oversizedCurrent =
          new ChangePasswordRequestDTO(multiByte80, NEW_PASSWORD, NEW_PASSWORD);

      assertThatThrownBy(() -> authService.changePassword(TEST_EMAIL, oversizedNew))
          .isInstanceOf(BusinessException.class)
          .hasMessageContaining("72 bytes");
      assertThatThrownBy(() -> authService.changePassword(TEST_EMAIL, oversizedCurrent))
          .isInstanceOf(BusinessException.class)
          .hasMessageContaining("72 bytes");
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve retornar 401 Unauthorized para acesso anônimo, token"
            + " malformado ou token expirado")
    void shouldReturn401ForAnonymousOrInvalidToken() throws Exception {
      String payloadJson = objectMapper.writeValueAsString(
          new ChangePasswordRequestDTO(TEST_PASSWORD, NEW_PASSWORD, NEW_PASSWORD));

      // Anônimo (sem header Authorization)
      mockMvc.perform(put(PASSWORD_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.error").value("Unauthorized"))
          .andExpect(jsonPath("$.path").value(PASSWORD_URL));

      // Token malformado
      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer token.malformado.invalido")
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));

      // Token expirado
      JwtProperties pastProps = new JwtProperties();
      pastProps.setSecret(jwtProperties.getSecret());
      pastProps.setExpiration(Duration.ofSeconds(1));
      JwtService pastService = new JwtService(
          pastProps, Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC));
      String expiredToken = pastService.generateToken(activeUser);

      mockMvc.perform(put(PASSWORD_URL)
              .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken)
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));
    }
  }

  @Nested
  @DisplayName("GET e PUT /api/v1/settings/company [US-50.1]")
  class CompanySettingsSecurityTests {

    private static final String UPDATED_COMPANY_NAME = "Alumiportas Matriz LTDA";
    private static final String UPDATED_TRADE_NAME = "Alumiportas Esquadrias";
    private static final String VALID_SETTINGS_CNPJ = "11.222.333/0001-81";
    private static final String UPDATED_PHONE = "(83) 99999-8888";
    private static final String SETTINGS_EMAIL = "contato@alumiportas.com.br";
    private static final String SETTINGS_ZIP_CODE = "58800-000";

    private CompanySettingsRequestDTO buildValidCompanySettingsPayload() {
      return new CompanySettingsRequestDTO(
          UPDATED_COMPANY_NAME,
          UPDATED_TRADE_NAME,
          VALID_SETTINGS_CNPJ,
          "Isento",
          UPDATED_PHONE,
          SETTINGS_EMAIL,
          SETTINGS_ZIP_CODE,
          "Rua Principal, 200 - Centro",
          "Sousa - PB");
    }

    @Test
    @DisplayName(
        "[Tabela de Decisão] Deve retornar 401 Unauthorized em GET e PUT /api/v1/settings/company"
            + " sem token ou com Bearer inválido")
    void shouldReturn401OnCompanySettingsWithoutOrWithInvalidToken() throws Exception {
      String payloadJson = objectMapper.writeValueAsString(buildValidCompanySettingsPayload());
      String invalidBearer = "Bearer token.malformado.invalido";

      mockMvc.perform(get(COMPANY_SETTINGS_URL))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.error").value("Unauthorized"))
          .andExpect(jsonPath("$.path").value(COMPANY_SETTINGS_URL));

      mockMvc.perform(get(COMPANY_SETTINGS_URL)
              .header(HttpHeaders.AUTHORIZATION, invalidBearer))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));

      mockMvc.perform(put(COMPANY_SETTINGS_URL)
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401))
          .andExpect(jsonPath("$.error").value("Unauthorized"))
          .andExpect(jsonPath("$.path").value(COMPANY_SETTINGS_URL));

      mockMvc.perform(put(COMPANY_SETTINGS_URL)
              .header(HttpHeaders.AUTHORIZATION, invalidBearer)
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName(
        "[Partição de Equivalência] Deve retornar 200 OK em GET e PUT /api/v1/settings/company"
            + " quando autenticado com Bearer JWT válido")
    void shouldReturn200OnGetAndPutCompanySettingsWithValidBearerToken() throws Exception {
      String token = performLoginAndExtractToken();
      String bearerHeader = "Bearer " + token;

      MvcResult getResult = mockMvc.perform(get(COMPANY_SETTINGS_URL)
              .header(HttpHeaders.AUTHORIZATION, bearerHeader))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.companyName").isNotEmpty())
          .andExpect(jsonPath("$.cnpj").isNotEmpty())
          .andReturn();
      assertThat(getResult.getRequest().getSession(false)).isNull();

      String payloadJson = objectMapper.writeValueAsString(buildValidCompanySettingsPayload());

      mockMvc.perform(put(COMPANY_SETTINGS_URL)
              .header(HttpHeaders.AUTHORIZATION, bearerHeader)
              .contentType(MediaType.APPLICATION_JSON)
              .content(payloadJson))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.companyName").value(UPDATED_COMPANY_NAME))
          .andExpect(jsonPath("$.tradeName").value(UPDATED_TRADE_NAME))
          .andExpect(jsonPath("$.cnpj").value(VALID_SETTINGS_CNPJ))
          .andExpect(jsonPath("$.phone").value(UPDATED_PHONE))
          .andExpect(jsonPath("$.email").value(SETTINGS_EMAIL))
          .andExpect(jsonPath("$.zipCode").value(SETTINGS_ZIP_CODE));

      mockMvc.perform(get(COMPANY_SETTINGS_URL)
              .header(HttpHeaders.AUTHORIZATION, bearerHeader))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.companyName").value(UPDATED_COMPANY_NAME))
          .andExpect(jsonPath("$.cnpj").value(VALID_SETTINGS_CNPJ));
    }
  }
}
