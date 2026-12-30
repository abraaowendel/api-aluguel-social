package com.api.aluguelsocial.models.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ProcessosLoteDTO(
        @NotEmpty(message = "Informe ao menos um beneficiário.")
        List<@NotNull @Positive Long> beneficiarioIds
) {}
