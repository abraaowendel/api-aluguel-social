package com.api.aluguelsocial.security;

import com.api.aluguelsocial.exceptions.UnauthorizedException;
import com.api.aluguelsocial.models.entities.RefreshToken;
import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.repositories.RefreshTokenRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;
    private static final Duration DEFAULT_REFRESH_EXPIRATION = Duration.ofDays(7);

    private final RefreshTokenRepository repository;
    private final Duration refreshExpiration;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repository, JwtProperties properties) {
        this.repository = repository;
        this.refreshExpiration = properties.refreshExpiration() != null
                && !properties.refreshExpiration().isNegative()
                && !properties.refreshExpiration().isZero()
                ? properties.refreshExpiration()
                : DEFAULT_REFRESH_EXPIRATION;
    }

    @Transactional
    public String emitirParaUsuario(Usuario usuario) {
        return criarToken(usuario, UUID.randomUUID());
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public RotacaoResultado rotacionar(String rawToken) {
        RefreshToken token = buscarParaRenovacao(rawToken);

        if (token.isRevogado()) {
            repository.revogarFamilia(token.getFamiliaId());
            log.warn("Reutilização de refresh token detectada. usuarioId={} familia={}",
                    token.getUsuario().getId(), token.getFamiliaId());
            throw new UnauthorizedException("Token inválido ou expirado.");
        }

        if (!token.getExpiraEm().isAfter(Instant.now())) {
            token.setRevogado(true);
            repository.save(token);
            throw new UnauthorizedException("Token inválido ou expirado.");
        }

        if (!token.getUsuario().isAtivo()) {
            repository.revogarFamilia(token.getFamiliaId());
            throw new UnauthorizedException("Token inválido ou expirado.");
        }

        token.setRevogado(true);
        repository.save(token);
        String novoRefreshToken = criarToken(token.getUsuario(), token.getFamiliaId());
        return new RotacaoResultado(token.getUsuario(), novoRefreshToken);
    }

    @Transactional
    public void revogarFamilia(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        repository.findByTokenHashForUpdate(hash(rawToken))
                .ifPresent(token -> repository.revogarFamilia(token.getFamiliaId()));
    }

    @Transactional
    public void revogarTodosDoUsuario(Long usuarioId) {
        repository.revogarTodosDoUsuario(usuarioId);
    }

    @Transactional
    public void excluirDoUsuario(Long usuarioId) {
        repository.excluirDoUsuario(usuarioId);
    }

    @Transactional
    public void limparExpirados() {
        repository.excluirExpirados(Instant.now());
    }

    private RefreshToken buscarParaRenovacao(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new UnauthorizedException("Token inválido ou expirado.");
        }
        return repository.findByTokenHashForUpdate(hash(rawToken))
                .orElseThrow(() -> new UnauthorizedException("Token inválido ou expirado."));
    }

    private String criarToken(Usuario usuario, UUID familiaId) {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant agora = Instant.now();
        RefreshToken token = new RefreshToken();
        token.setTokenHash(hash(rawToken));
        token.setUsuario(usuario);
        token.setFamiliaId(familiaId);
        token.setCriadoEm(agora);
        token.setExpiraEm(agora.plus(refreshExpiration));
        token.setRevogado(false);
        repository.save(token);
        return rawToken;
    }

    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", e);
        }
    }

    public record RotacaoResultado(Usuario usuario, String novoRefreshToken) {
    }
}