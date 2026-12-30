package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import com.api.aluguelsocial.models.enums.Status;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.br.CPF;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BeneficiarioDTO(
        Long id,
        @NotBlank(message = "Campo Nome completo não poder ser vazio.")
        String nomeCompleto,
        @CPF
        @NotBlank(message = "Campo CPF não poder ser vazio.")
        String cpf,
        String contato,
        @Valid @NotNull(message = "Endereço não pode ser nulo.")
        Endereco endereco,
        @Valid @NotNull(message = "Dados bancarios não pode ser nulo.")
        DadosBancarios dadosBancarios,
        @Valid @NotNull(message = "Status  não pode ser nulo.")
        Status status,
        @Positive(message = "Valor deve ser positivo")
        BigDecimal valorAutorizado,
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
                b.getStatus(),
                b.getValorAutorizado(),
                b.getCriadoEm(),
                b.getAtualizadoEm()
        );
    }

    public static Beneficiario toEntity(BeneficiarioDTO dto) {
        return new Beneficiario(
                dto.id(),
                dto.nomeCompleto(),
                dto.cpf(),
                dto.contato(),
                dto.valorAutorizado(),
                dto.endereco(),
                dto.dadosBancarios(),
                dto.status(),
                dto.criadoEm(),
                dto.atualizadoEm()
        );
    }
}
