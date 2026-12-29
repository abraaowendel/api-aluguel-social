package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.br.CPF;

import java.math.BigDecimal;

public record BeneficiarioCreateDTO(
        @NotBlank(message = "Campo Nome não poder ser vazio.")
        String nomeCompleto,
        @CPF
        @NotBlank(message = "Campo CPF não poder ser vazio.")
        String cpf,
        String contato,
        @Valid @NotNull(message = "Campo Endereço não poder ser nulo.")
        Endereco endereco,
        @Valid @NotNull(message = "Campo Dados Bancarios não poder ser nulo.")
        DadosBancarios dadosBancarios,
        @Positive(message = "Valor deve ser positivo")
        BigDecimal valorAutorizado
) {

}
