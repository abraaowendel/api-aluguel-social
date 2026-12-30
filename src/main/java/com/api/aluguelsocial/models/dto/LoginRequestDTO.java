package com.api.aluguelsocial.models.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(
        @NotBlank(message = "Login é obrigatório.")
        @Size(max = 100, message = "Login inválido.")
        String login,
        @NotBlank(message = "Senha é obrigatória.")
        @Size(max = 72, message = "Senha inválida.")
        String senha
) {
}