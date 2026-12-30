package com.api.aluguelsocial.services;

import com.api.aluguelsocial.exceptions.ResourceAlreadyExistsException;
import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.dto.UsuarioCreateDTO;
import com.api.aluguelsocial.models.dto.UsuarioDTO;
import com.api.aluguelsocial.models.dto.UsuarioUpdateDTO;
import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.models.enums.Role;
import com.api.aluguelsocial.repositories.UsuarioRepository;
import com.api.aluguelsocial.security.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final Pattern LOGIN_VALIDO = Pattern.compile("^[a-z0-9._@-]{3,100}$");
    private static final int SENHA_MINIMA_CARACTERES = 8;
    private static final int SENHA_MAXIMA_BYTES = 72;

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Transactional(readOnly = true)
    public PageResponse<UsuarioDTO> listar(Pageable pageable) {
        Page<Usuario> page = usuarioRepository.findAll(pageable);
        return new PageResponse<>(
                page.getContent().stream().map(UsuarioDTO::fromEntity).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscar(Long id) {
        return UsuarioDTO.fromEntity(buscarEntidade(id));
    }

    @Transactional
    public UsuarioDTO criar(UsuarioCreateDTO dto) {
        String login = normalizarLogin(dto.login());
        validarLogin(login);
        validarSenha(dto.senha());

        if (usuarioRepository.existsByLogin(login)) {
            throw new ResourceAlreadyExistsException("Login já cadastrado.");
        }

        Instant agora = Instant.now();
        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenhaHash(passwordEncoder.encode(dto.senha()));
        usuario.setRole(dto.role());
        usuario.setAtivo(true);
        usuario.setCriadoEm(agora);
        usuario.setAtualizadoEm(agora);

        return UsuarioDTO.fromEntity(usuarioRepository.save(usuario));
    }

    @Transactional
    public void atualizar(Long id, UsuarioUpdateDTO dto) {
        Usuario usuario = buscarEntidade(id);
        boolean ehProprioUsuario = usuarioAutenticado()
                .map(atual -> Objects.equals(atual.getId(), usuario.getId()))
                .orElse(false);

        Role novaRole = dto.role() != null ? dto.role() : usuario.getRole();
        boolean novoAtivo = dto.ativo() != null ? dto.ativo() : usuario.isAtivo();
        boolean adminAtivo = usuario.getRole() == Role.ADMIN && usuario.isAtivo();

        if (ehProprioUsuario && novaRole != usuario.getRole()) {
            throw new IllegalArgumentException("Não é permitido alterar a própria role.");
        }
        if (ehProprioUsuario && !novoAtivo) {
            throw new IllegalArgumentException("Não é permitido desativar o próprio usuário.");
        }
        if (adminAtivo && (novaRole != Role.ADMIN || !novoAtivo)
                && usuarioRepository.countByRoleAndAtivoTrue(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("Deve existir ao menos um ADMIN ativo.");
        }

        boolean revogarTokens = false;

        if (dto.login() != null) {
            String login = normalizarLogin(dto.login());
            validarLogin(login);
            if (!login.equals(usuario.getLogin())) {
                if (usuarioRepository.existsByLoginAndIdNot(login, id)) {
                    throw new ResourceAlreadyExistsException("Login já cadastrado.");
                }
                usuario.setLogin(login);
                revogarTokens = true;
            }
        }

        if (dto.senha() != null) {
            validarSenha(dto.senha());
            usuario.setSenhaHash(passwordEncoder.encode(dto.senha()));
            revogarTokens = true;
        }

        if (novaRole != usuario.getRole()) {
            usuario.setRole(novaRole);
            revogarTokens = true;
        }

        if (novoAtivo != usuario.isAtivo()) {
            usuario.setAtivo(novoAtivo);
            revogarTokens = true;
        }

        usuario.setAtualizadoEm(Instant.now());

        if (revogarTokens) {
            refreshTokenService.revogarTodosDoUsuario(id);
        }
    }

    @Transactional
    public void deletar(Long id) {
        Usuario usuario = buscarEntidade(id);

        boolean ehProprioUsuario = usuarioAutenticado()
                .map(atual -> Objects.equals(atual.getId(), usuario.getId()))
                .orElse(false);
        if (ehProprioUsuario) {
            throw new IllegalArgumentException("Não é permitido excluir o próprio usuário.");
        }
        if (usuario.getRole() == Role.ADMIN && usuario.isAtivo()
                && usuarioRepository.countByRoleAndAtivoTrue(Role.ADMIN) <= 1) {
            throw new IllegalArgumentException("Deve existir ao menos um ADMIN ativo.");
        }

        refreshTokenService.excluirDoUsuario(id);
        usuarioRepository.delete(usuario);
    }

    private Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
    }

    private Optional<Usuario> usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        return usuarioRepository.findByLogin(normalizarLogin(authentication.getName()));
    }

    private static String normalizarLogin(String login) {
        return login == null ? "" : login.trim().toLowerCase(Locale.ROOT);
    }

    private static void validarLogin(String login) {
        if (login == null || !LOGIN_VALIDO.matcher(login).matches()) {
            throw new IllegalArgumentException("Login inválido.");
        }
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.length() < SENHA_MINIMA_CARACTERES
                || senha.getBytes(StandardCharsets.UTF_8).length > SENHA_MAXIMA_BYTES) {
            throw new IllegalArgumentException("Senha deve ter entre 8 e 72 bytes.");
        }
    }
}