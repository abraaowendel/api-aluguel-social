package com.api.aluguelsocial.security;

import com.api.aluguelsocial.models.entities.Usuario;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private static final int MIN_SECRET_BYTES = 32;
    private static final Duration DEFAULT_ACCESS_EXPIRATION = Duration.ofMinutes(15);
    private static final Duration CLOCK_SKEW = Duration.ofSeconds(30);

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final String issuer;
    private final String audience;
    private final Duration accessExpiration;

    public JwtService(JwtProperties properties) {
        String secret = properties.secret();
        if (secret == null || secret.isBlank() || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET não configurado ou com tamanho insuficiente (mínimo de 32 bytes).");
        }

        SecretKey secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.issuer = hasText(properties.issuer()) ? properties.issuer().trim() : "aluguel-social-api";
        this.audience = hasText(properties.audience()) ? properties.audience().trim() : "aluguel-social-client";
        this.accessExpiration = properties.accessExpiration() != null && !properties.accessExpiration().isNegative()
                && !properties.accessExpiration().isZero()
                ? properties.accessExpiration()
                : DEFAULT_ACCESS_EXPIRATION;

        this.encoder = NimbusJwtEncoder.withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();

        NimbusJwtDecoder nimbusDecoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {
            List<String> audiences = jwt.getAudience();
            if (audiences != null && audiences.contains(this.audience)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "Token inválido.", null));
        };

        nimbusDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(CLOCK_SKEW),
                new JwtIssuerValidator(this.issuer),
                audienceValidator
        ));

        this.decoder = nimbusDecoder;
    }

    public TokenAcesso gerarAccessToken(Usuario usuario) {
        return gerarAccessToken(usuario, Instant.now());
    }

    TokenAcesso gerarAccessToken(Usuario usuario, Instant emitidoEm) {
        Instant expiraEm = emitidoEm.plus(accessExpiration);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(usuario.getLogin())
                .issuedAt(emitidoEm)
                .expiresAt(expiraEm)
                .id(UUID.randomUUID().toString())
                .claim("role", usuario.getRole().name())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenAcesso(token, accessExpiration.toSeconds());
    }

    public Jwt decodificar(String token) {
        return decoder.decode(token);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record TokenAcesso(String token, long expiresIn) {
    }
}