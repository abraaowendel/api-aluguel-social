package com.api.aluguelsocial.models.entities;

import com.api.aluguelsocial.models.enums.Status;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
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
    @Enumerated(EnumType.STRING)
    private Status status;
    private LocalDate criadoEm;
    private LocalDate atualizadoEm;


}

