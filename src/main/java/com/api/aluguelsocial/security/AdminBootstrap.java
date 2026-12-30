package com.api.aluguelsocial.security;

import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.models.enums.Role;
import com.api.aluguelsocial.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private static final Pattern LOGIN_VALIDO = Pattern.compile("^[a-z0-9._@-]{3,100}$");
    private static final int SENHA_MINIMA_BYTES = 12;
    private static final int SENHA_MAXIMA_BYTES = 72;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapAdminProperties properties;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        String login = properties.login() == null ? "" : properties.login().trim().toLowerCase(Locale.ROOT);
        String senha = properties.password() == null ? "" : properties.password();

        if (login.isBlank() && senha.isBlank()) {
            log.warn("Nenhum usuário cadastrado. Defina BOOTSTRAP_ADMIN_LOGIN e "
                    + "BOOTSTRAP_ADMIN_PASSWORD para criar o primeiro ADMIN.");
            return;
        }

        if (!LOGIN_VALIDO.matcher(login).matches()) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_LOGIN inválido. "
                    + "Use de 3 a 100 caracteres entre letras, números, ponto, hífen, underscore ou @.");
        }
        int bytesSenha = senha.getBytes(StandardCharsets.UTF_8).length;
        if (bytesSenha < SENHA_MINIMA_BYTES || bytesSenha > SENHA_MAXIMA_BYTES) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD deve ter entre 12 e 72 bytes.");
        }

        Instant agora = Instant.now();
        Usuario admin = new Usuario();
        admin.setLogin(login);
        admin.setSenhaHash(passwordEncoder.encode(senha));
        admin.setRole(Role.ADMIN);
        admin.setAtivo(true);
        admin.setCriadoEm(agora);
        admin.setAtualizadoEm(agora);
        usuarioRepository.save(admin);

        log.info("Primeiro ADMIN criado via bootstrap. login={}", login);
    }
}