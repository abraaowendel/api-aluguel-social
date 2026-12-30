package com.api.aluguelsocial.models.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDTO(Long quantidadeBeneficiariosAtivos,
                           Long quantidadeBeneficiariosInativos,
                           Long quantidadeBeneficiariosTotal,
                           BigDecimal despesaTotalPorReferencia,
                           Long quantidadeRecibosGeradosPorReferencia,
                           List<BeneficiarioMinDashboardDTO> beneficiarios) {
}
