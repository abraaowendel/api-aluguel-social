package com.api.aluguelsocial.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "TB_RECIBOS")
public class Recibo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private double valor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiario_id", nullable = false)
    private Beneficiario beneficiario;
    private LocalDate referencia;


}
