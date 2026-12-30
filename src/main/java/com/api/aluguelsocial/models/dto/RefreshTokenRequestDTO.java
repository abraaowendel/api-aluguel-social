package com.api.aluguelsocial.models.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequestDTO(
        @NotBlank(message = "Refresh token é obrigatório.")
        @Size(max = 256, message = "Refresh token inválido.")
        String refreshToken
) {
}