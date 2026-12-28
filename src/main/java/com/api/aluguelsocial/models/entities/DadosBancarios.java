package com.api.aluguelsocial.models.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DadosBancarios {

    @Column(name = "banco", length = 30)
    private String banco;
    @Column(name = "agencia", length = 10)
    private String agencia;
    @Column(name = "numeroConta", length = 50)
    private String numeroConta;
}
