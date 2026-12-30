package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.Endereco;

import java.time.LocalDate;

public record BeneficiarioMinDTO(
        String nomeCompleto,
        String cpf,
        Endereco endereco,
        LocalDate criadoEm
) {


    public static BeneficiarioMinDTO fromEntity(Beneficiario b) {
        return new BeneficiarioMinDTO(
                b.getNomeCompleto(),
                b.getCpf(),
                b.getEndereco(),
                b.getCriadoEm()
        );
    }
}
