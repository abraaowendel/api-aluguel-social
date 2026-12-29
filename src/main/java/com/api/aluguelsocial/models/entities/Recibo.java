package com.api.aluguelsocial.models.entities;

import com.api.aluguelsocial.models.converters.YearMonthConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "TB_RECIBOS", uniqueConstraints = {
        @UniqueConstraint(name = "uk_recibo_beneficiario_referencia", columnNames = {"beneficiario_id", "referencia"})
})
public class Recibo {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private BigDecimal valor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiario_id", nullable = false)
    private Beneficiario beneficiario;
    @Column(nullable = false)
    @Convert(converter = YearMonthConverter.class)
    private YearMonth referencia;

}
