package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Recibo;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.YearMonth;

public record ReciboCreateDTO(@NotNull(message = "Beneficiario nao pode ser nulo") BeneficiarioDTO beneficiario,
                              @NotNull(message = "Referência não pode ser nula")
                              @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM") YearMonth referencia) {

    public static ReciboCreateDTO fromEntity(Recibo r) {
        return new ReciboCreateDTO(BeneficiarioDTO.fromEntity(r.getBeneficiario()), r.getReferencia());
    }
}
