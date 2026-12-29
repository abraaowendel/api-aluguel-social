package com.api.aluguelsocial.services;

import com.api.aluguelsocial.models.dto.DashboardDTO;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Service
public class EstatisticasService {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ReciboRepository reciboRepository;

    public DashboardDTO dashboard() {
        return new DashboardDTO(
                beneficiarioRepository.count(),
                despesaTotal()
        );
    }

    public Long quantidadeBeneficiarios() {
        return beneficiarioRepository.count();
    }

    public BigDecimal despesaTotal() {
        return beneficiarioRepository.somarValorAutorizado()
                .orElse(BigDecimal.ZERO);
    }


}
