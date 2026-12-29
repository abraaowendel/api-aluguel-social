package com.api.aluguelsocial.models.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "TB_BENEFICIARIOS")
public class Beneficiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String nomeCompleto;
    @Column(nullable = false, unique = true)
    private String cpf;
    private String contato;
    @Column(nullable = false)
    private BigDecimal valorAutorizado;
    @Embedded
    private Endereco endereco;
    @Embedded
    private DadosBancarios dadosBancarios;
    private LocalDate criadoEm;
    private LocalDate atualizadoEm;


}

