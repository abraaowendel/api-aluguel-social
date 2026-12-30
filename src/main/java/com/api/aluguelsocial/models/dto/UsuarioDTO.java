package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Usuario;
import com.api.aluguelsocial.models.enums.Role;

import java.time.Instant;

public record UsuarioDTO(
        Long id,
        String login,
        Role role,
        boolean ativo,
        Instant criadoEm,
        Instant atualizadoEm
) {
    public static UsuarioDTO fromEntity(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                usuario.isAtivo(),
                usuario.getCriadoEm(),
                usuario.getAtualizadoEm()
        );
    }
}