package com.api.aluguelsocial.services;

import com.api.aluguelsocial.models.dto.BeneficiarioMinDashboardDTO;
import com.api.aluguelsocial.models.dto.DashboardDTO;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RequiredArgsConstructor
@Service
public class EstatisticasService {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ReciboRepository reciboRepository;

    public DashboardDTO dashboard() {
        return new DashboardDTO(
                beneficiarioRepository.countByStatus(Status.ATIVO),
                beneficiarioRepository.countByStatus(Status.INATIVO),
                beneficiarioRepository.count(),
                despesaTotalPorReferencia(YearMonth.now()),
                reciboRepository.countByReferencia(YearMonth.now()),
                buscarUsuariosPorMes(YearMonth.now()));
    }

    public Long quantidadeBeneficiariosGeral() {
        return beneficiarioRepository.count();
    }

    public Long quantidadeBeneficiariosStatus(Status status) {
        return beneficiarioRepository.countByStatus(status);
    }

    public Long quantidadeRecibosGeradosPorReferencia(YearMonth referencia) {
        return reciboRepository.countByReferencia(referencia);
    }

    public BigDecimal despesaTotalPorReferencia(YearMonth referencia) {
        return reciboRepository
                .somarValorRecibos(referencia)
                .orElse(BigDecimal.ZERO);
    }

    public List<BeneficiarioMinDashboardDTO> buscarUsuariosPorMes(YearMonth referencia) {
        LocalDate inicio = referencia.atDay(1);
        LocalDate fim = referencia.plusMonths(1).atDay(1);

        return beneficiarioRepository.buscarUsuariosPorMes(inicio, fim).stream()
                .map(BeneficiarioMinDashboardDTO::fromEntity)
                .toList();
    }
}
