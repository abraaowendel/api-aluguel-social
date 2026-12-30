package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.enums.Role;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateDTO(
        @Size(min = 3, max = 100, message = "Login deve ter entre 3 e 100 caracteres.")
        @Pattern(regexp = "^[A-Za-z0-9._@-]+$", message = "Login contém caracteres inválidos.")
        String login,
        @Size(min = 8, max = 72, message = "Senha deve ter entre 8 e 72 caracteres.")
        String senha,
        Role role,
        Boolean ativo
) {
}