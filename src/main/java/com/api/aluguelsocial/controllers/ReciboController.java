package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.dto.ReciboDTO;
import com.api.aluguelsocial.services.ReciboService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/recibos")
public class ReciboController {
    private final ReciboService reciboService;

    @GetMapping
    public ResponseEntity<PageResponse<ReciboDTO>> listarRecibosPaginados(String nomeCompleto, String cpf, LocalDate referencia, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).
                body(reciboService.listarRecibosPaginados(nomeCompleto, cpf, referencia, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReciboDTO> listarReciboPorId (@PathVariable UUID id){
        return ResponseEntity.status(HttpStatus.OK).body(reciboService.listarReciboPorId(id));
    }

    @GetMapping("/beneficiario/{id}")
    public ResponseEntity<List<ReciboDTO>> listarRecibosDeBeneficiario (@PathVariable Long beneficiarioId){
        return ResponseEntity.status(HttpStatus.OK).body(reciboService.listarRecibosBeneficiario(beneficiarioId));
    }
}
