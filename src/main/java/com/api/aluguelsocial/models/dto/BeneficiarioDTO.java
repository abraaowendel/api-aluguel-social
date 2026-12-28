package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record BeneficiarioDTO(
        Long id,
        String nomeCompleto,
        String cpf,
        String contato,
        Endereco endereco,
        DadosBancarios dadosBancarios,
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate criadoEm,
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate atualizadoEm
) {
    public static BeneficiarioDTO fromEntity(Beneficiario b) {
        return new BeneficiarioDTO(
                b.getId(),
                b.getNomeCompleto(),
                b.getCpf(),
                b.getContato(),
                b.getEndereco(),
                b.getDadosBancarios(),
                b.getCriadoEm(),
                b.getAtualizadoEm()
        );
    }
}
