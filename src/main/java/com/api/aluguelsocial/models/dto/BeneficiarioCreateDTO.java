package com.api.aluguelsocial.models.dto;

import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;

public record BeneficiarioCreateDTO(
        @NotBlank(message = "Campo Nome não poder ser vazio.")
        String nomeCompleto,
        @CPF
        @NotBlank(message = "Campo CPF não poder ser vazio.")
        String cpf,
        String contato,
        @NotNull(message = "Campo Endereço não poder ser nulo.")
        Endereco endereco,
        @NotNull(message = "Campo Dados Bancarios não poder ser nulo.")
        DadosBancarios dadosBancarios
) {

}
