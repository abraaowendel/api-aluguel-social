package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import jakarta.validation.Valid;

public record BeneficiarioMinDTO(
        Long id,
        String nomeCompleto,
        String cpf,
        Endereco endereco,
        DadosBancarios dadosBancarios
) {


    public static BeneficiarioMinDTO fromEntity(Beneficiario b) {
        return new BeneficiarioMinDTO(
                b.getId(),
                b.getNomeCompleto(),
                b.getCpf(),
                b.getEndereco(),
                b.getDadosBancarios()
        );
    }
}
