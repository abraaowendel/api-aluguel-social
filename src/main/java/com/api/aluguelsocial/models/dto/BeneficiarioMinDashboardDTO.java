package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import jakarta.validation.Valid;

public record BeneficiarioMinDashboardDTO(
        Long id,
        String nomeCompleto,
        String cpf,
        Endereco endereco,
        DadosBancarios dadosBancarios
) {


    public static BeneficiarioMinDashboardDTO fromEntity(Beneficiario b) {
        return new BeneficiarioMinDashboardDTO(
                b.getId(),
                b.getNomeCompleto(),
                b.getCpf(),
                b.getEndereco(),
                b.getDadosBancarios()
        );
    }
}
