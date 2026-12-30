package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.models.dto.DashboardDTO;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.services.EstatisticasService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.YearMonth;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/estatistica")
public class EstatisticaController {

    private final EstatisticasService estatisticasService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDTO> dashboard() {
        return ResponseEntity.status(HttpStatus.OK).body(estatisticasService.dashboard());
    }

    @GetMapping("/beneficiarios/total")
    public ResponseEntity<Long> quantidadeBeneficiarios() {
        return ResponseEntity.status(HttpStatus.OK).body(estatisticasService.quantidadeBeneficiariosGeral());
    }

    @GetMapping("/beneficiarios/{status}")
    public ResponseEntity<Long> quantidadeBeneficiariosPorStatus(@PathVariable Status status) {
        return ResponseEntity.status(HttpStatus.OK).body(estatisticasService.quantidadeBeneficiariosStatus(status));
    }

    @GetMapping("/recibos/{referencia}")
    public ResponseEntity<Long> quantidadeBeneficiariosPorStatus(@PathVariable YearMonth referencia) {
        return ResponseEntity.status(HttpStatus.OK).body(estatisticasService.quantidadeRecibosGeradosPorReferencia(referencia));
    }

    @GetMapping("/recibos/despesa/{referencia}")
    public ResponseEntity<BigDecimal> despesaTotalPorReferencia(@PathVariable YearMonth referencia) {
        return ResponseEntity.status(HttpStatus.OK).body(estatisticasService.despesaTotalPorReferencia(referencia));
    }

}
