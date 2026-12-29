package com.api.aluguelsocial.models.entities;

import com.api.aluguelsocial.models.enums.Bairro;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Endereco {
    @NotBlank(message = "Logradouro é obrigatório.")
    @Size(max = 150)
    @Column(name = "logradouro", length = 150, nullable = false)
    private String logradouro;
    @Size(max = 20)
    @Column(name = "numero", length = 20)
    private String numero;
    @NotNull(message = "Bairro é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(name = "bairro", length = 100, nullable = false)
    private Bairro bairro;
}
