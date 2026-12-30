package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.enums.Status;
import jakarta.validation.constraints.NotNull;

public record BeneficiarioUpdateStatusDTO(@NotNull(message = "Status não pode ser nulo.") Status status) {
}
