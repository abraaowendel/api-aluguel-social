package com.api.aluguelsocial.security;

import com.api.aluguelsocial.exceptions.TooManyRequestsException;
import com.api.aluguelsocial.exceptions.UnauthorizedException;
import com.api.aluguelsocial.models.dto.AuthResponseDTO;
import com.api.aluguelsocial.models.dto.LoginRequestDTO;
import com.api.aluguelsocial.models.dto.RefreshTokenRequestDTO;
import com.api.aluguelsocial.models.dto.UsuarioDTO;
import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.repositories.UsuarioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

@Slf4j
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final LoginRateLimiter loginRateLimiter;
    private final String hashFicticio;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       RefreshTokenService refreshTokenService,
                       LoginRateLimiter loginRateLimiter) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.loginRateLimiter = loginRateLimiter;
        this.hashFicticio = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public AuthResponseDTO login(LoginRequestDTO dto, String ip) {
        String login = normalizarLogin(dto.login());
        String senha = dto.senha() == null ? "" : dto.senha();

        OptionalLong bloqueadoAte = loginRateLimiter.retryAfterSeconds(ip, login);
        if (bloqueadoAte.isPresent()) {
            log.warn("Login bloqueado por excesso de tentativas. ip={}", ip);
            throw new TooManyRequestsException(
                    "Muitas tentativas de login. Tente novamente mais tarde.",
                    bloqueadoAte.getAsLong());
        }

        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login);
        String hash = usuarioOpt.map(Usuario::getSenhaHash).orElse(hashFicticio);
        boolean tamanhoValido = senha.getBytes(StandardCharsets.UTF_8).length <= 72;
        boolean senhaValida = tamanhoValido && passwordEncoder.matches(senha, hash);

        if (usuarioOpt.isEmpty() || !senhaValida || !usuarioOpt.get().isAtivo()) {
            loginRateLimiter.registrarFalha(ip, login);
            log.warn("Tentativa de login inválida. ip={}", ip);
            throw new UnauthorizedException("Credenciais inválidas.");
        }

        Usuario usuario = usuarioOpt.get();
        loginRateLimiter.registrarSucesso(ip, login);
        refreshTokenService.limparExpirados();

        String refreshToken = refreshTokenService.emitirParaUsuario(usuario);
        log.info("Login realizado com sucesso. usuarioId={} role={} ip={}",
                usuario.getId(), usuario.getRole(), ip);
        return resposta(usuario, refreshToken);
    }

    public AuthResponseDTO refresh(RefreshTokenRequestDTO dto) {
        RefreshTokenService.RotacaoResultado rotacao = refreshTokenService.rotacionar(dto.refreshToken());
        Usuario usuario = rotacao.usuario();
        log.info("Token renovado com sucesso. usuarioId={}", usuario.getId());
        return resposta(usuario, rotacao.novoRefreshToken());
    }

    public void logout(RefreshTokenRequestDTO dto) {
        refreshTokenService.revogarFamilia(dto.refreshToken());
        log.info("Logout processado.");
    }

    public UsuarioDTO usuarioAtual(String login) {
        Usuario usuario = usuarioRepository.findByLogin(normalizarLogin(login))
                .orElseThrow(() -> new UnauthorizedException("Autenticação necessária."));
        return UsuarioDTO.fromEntity(usuario);
    }

    private AuthResponseDTO resposta(Usuario usuario, String refreshToken) {
        JwtService.TokenAcesso accessToken = jwtService.gerarAccessToken(usuario);
        return new AuthResponseDTO(accessToken.token(), refreshToken, "Bearer", accessToken.expiresIn());
    }

    private static String normalizarLogin(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }
}