package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Recibo;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

public record ReciboDTO(UUID id, BigDecimal valor, BeneficiarioMinDTO beneficiario,
                        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-MM") YearMonth referencia) {

    public static ReciboDTO fromEntity(Recibo r) {
        return new ReciboDTO(r.getId(), r.getValor(), BeneficiarioMinDTO.fromEntity(r.getBeneficiario()), r.getReferencia());
    }
}
