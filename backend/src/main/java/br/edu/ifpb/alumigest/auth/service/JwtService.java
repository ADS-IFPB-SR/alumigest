package br.edu.ifpb.alumigest.auth.service;

import br.edu.ifpb.alumigest.auth.config.JwtProperties;
import br.edu.ifpb.alumigest.auth.domain.User;
import br.edu.ifpb.alumigest.auth.exception.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Serviço de emissão e validação de tokens JWT assinados com HMAC-SHA256 (US-48.1).
 *
 * <p>O {@code subject} do token é o e-mail da conta; {@code uid} e {@code name} são emitidos como
 * claims auxiliares. Apenas o algoritmo HS256 é aceito na validação.
 */
@Service
@SuppressWarnings("java:S2143") // io.jsonwebtoken.Clock#now() exige retorno java.util.Date
public class JwtService {

  /** Tamanho mínimo do segredo em bytes (256 bits) exigido pelo HMAC-SHA256. */
  static final int MIN_SECRET_BYTES = 32;

  static final String CLAIM_USER_ID = "uid";
  static final String CLAIM_NAME = "name";
  static final String CLAIM_ISSUED_AT_MS = "iat_ms";
  private static final String ALGORITHM_HS256 = "HS256";
  private static final long MAX_MONOTONIC_SKEW_MS = 1_000L;

  private final SecretKey signingKey;
  private final Duration expiration;
  private final Clock clock;

  @Autowired
  public JwtService(JwtProperties properties) {
    this(properties, Clock.systemUTC());
  }

  /**
   * Construtor com relógio injetável (utilizado para testar expiração de forma determinística).
   *
   * @param properties propriedades do JWT (segredo e validade)
   * @param clock relógio de referência para emissão e validação
   */
  public JwtService(JwtProperties properties, Clock clock) {
    Objects.requireNonNull(properties, "As propriedades JWT são obrigatórias.");
    this.clock = Objects.requireNonNull(clock, "O relógio é obrigatório.");
    this.signingKey = buildSigningKey(properties.getSecret());
    this.expiration = requirePositive(properties.getExpiration());
  }

  /**
   * Emite um token JWT assinado para a conta informada, incluindo a claim {@code iat_ms} com
   * precisão em milissegundos para revogação determinística em trocas de senha.
   *
   * @param user conta autenticada
   * @return token JWT compacto (header.payload.signature)
   */
  public String generateToken(User user) {
    Objects.requireNonNull(user, "A conta é obrigatória para emissão do token.");
    Instant now = resolveIssuedAt(user, clock.instant());
    Instant expiresAt = now.plus(expiration);
    return Jwts.builder()
        .subject(user.getEmail())
        .claim(CLAIM_USER_ID, user.getId() != null ? user.getId().toString() : null)
        .claim(CLAIM_NAME, user.getName())
        .claim(Claims.ISSUED_AT, now.getEpochSecond())
        .claim(CLAIM_ISSUED_AT_MS, now.toEpochMilli())
        .claim(Claims.EXPIRATION, expiresAt.getEpochSecond())
        .signWith(signingKey, Jwts.SIG.HS256)
        .compact();
  }

  /**
   * Extrai o subject (e-mail da conta) de um token válido.
   *
   * @param token token JWT compacto
   * @return subject do token
   * @throws InvalidTokenException se o token for inválido, expirado ou adulterado
   */
  public String extractSubject(String token) {
    return parseClaims(token).getSubject();
  }

  /**
   * Extrai o instante de emissão de um token válido, priorizando {@code iat_ms} (milissegundos)
   * com fallback para a claim padrão {@code iat} (segundos).
   *
   * @param token token JWT compacto
   * @return instante de emissão do token
   * @throws InvalidTokenException se o token for inválido, expirado ou não possuir emissão
   */
  public Instant extractIssuedAt(String token) {
    return extractIssuedAtInstant(parseClaims(token));
  }

  /**
   * Extrai a data de expiração de um token válido.
   *
   * @param token token JWT compacto
   * @return instante de expiração
   * @throws InvalidTokenException se o token for inválido, expirado ou adulterado
   */
  public Instant extractExpiration(String token) {
    return extractExpirationInstant(parseClaims(token));
  }

  /**
   * Indica se o token possui assinatura válida e não está expirado.
   *
   * @param token token JWT compacto
   * @return {@code true} se válido; {@code false} caso contrário (sem lançar exceção)
   */
  public boolean isTokenValid(String token) {
    try {
      parseClaims(token);
      return true;
    } catch (InvalidTokenException e) {
      return false;
    }
  }

  /**
   * Validade configurada para os tokens emitidos.
   *
   * @return duração de validade
   */
  public Duration getExpiration() {
    return expiration;
  }

  private Claims parseClaims(String token) {
    if (token == null || token.isBlank()) {
      throw new InvalidTokenException("O token JWT é obrigatório.");
    }
    try {
      Jws<Claims> jws = Jwts.parser()
          .verifyWith(signingKey)
          .clock(() -> java.util.Date.from(clock.instant())) // NOSONAR
          .build()
          .parseSignedClaims(token);
      if (!ALGORITHM_HS256.equals(jws.getHeader().getAlgorithm())) {
        throw new InvalidTokenException("Algoritmo de assinatura do token não suportado.");
      }
      Claims claims = jws.getPayload();
      Instant expiresAt = extractExpirationInstant(claims);
      if (!expiresAt.isAfter(clock.instant())) {
        throw new InvalidTokenException("Token JWT inválido ou expirado.");
      }
      return claims;
    } catch (JwtException | IllegalArgumentException e) {
      throw new InvalidTokenException("Token JWT inválido ou expirado.", e);
    }
  }

  private static Instant resolveIssuedAt(User user, Instant now) {
    if (user.getUpdatedAt() == null) {
      return now;
    }
    Instant updatedAtMs = user.getUpdatedAt().toInstant().truncatedTo(ChronoUnit.MILLIS);
    long skewMs = Duration.between(now.truncatedTo(ChronoUnit.MILLIS), updatedAtMs).toMillis();
    if (skewMs > 0 && skewMs <= MAX_MONOTONIC_SKEW_MS) {
      return updatedAtMs;
    }
    return now;
  }

  private static Instant extractIssuedAtInstant(Claims claims) {
    if (claims.get(CLAIM_ISSUED_AT_MS) instanceof Number iatMillis) {
      return Instant.ofEpochMilli(iatMillis.longValue());
    }
    if (claims.get(Claims.ISSUED_AT) instanceof Number iatSeconds) {
      return Instant.ofEpochSecond(iatSeconds.longValue());
    }
    throw new InvalidTokenException("Token JWT sem data de emissão válida.");
  }

  private static Instant extractExpirationInstant(Claims claims) {
    if (claims.get(Claims.EXPIRATION) instanceof Number expSeconds) {
      return Instant.ofEpochSecond(expSeconds.longValue());
    }
    throw new InvalidTokenException("Token JWT sem data de expiração válida.");
  }

  private static SecretKey buildSigningKey(String secret) {
    if (secret == null || secret.isBlank()) {
      throw new IllegalStateException("O segredo JWT (JWT_SECRET) não foi configurado.");
    }
    byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
    if (bytes.length < MIN_SECRET_BYTES) {
      throw new IllegalStateException(
          "O segredo JWT deve possuir no mínimo " + MIN_SECRET_BYTES + " bytes (256 bits).");
    }
    return Keys.hmacShaKeyFor(bytes);
  }

  private static Duration requirePositive(Duration value) {
    if (value == null || value.isZero() || value.isNegative()) {
      throw new IllegalStateException("A validade do token JWT deve ser positiva.");
    }
    return value;
  }
}
