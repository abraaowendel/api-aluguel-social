package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Recibo;

import java.time.LocalDate;
import java.util.UUID;

public record ReciboDTO(UUID id, double valor, BeneficiarioMinDTO beneficiario, LocalDate referencia) {


    public static ReciboDTO fromEntity(Recibo r) {
        return new ReciboDTO(r.getId(), r.getValor(), BeneficiarioMinDTO.fromEntity(r.getBeneficiario()), r.getReferencia());
    }
}
