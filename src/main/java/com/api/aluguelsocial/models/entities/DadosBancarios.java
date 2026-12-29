package com.api.aluguelsocial.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class DadosBancarios {

    @NotNull
    @NotBlank
    @Column(name = "banco", length = 30)
    private String banco;
    @NotNull
    @NotBlank
    @Column(name = "agencia", length = 10)
    private String agencia;
    @NotNull
    @NotBlank
    @Column(name = "numeroConta", length = 50)
    private String numeroConta;
}
