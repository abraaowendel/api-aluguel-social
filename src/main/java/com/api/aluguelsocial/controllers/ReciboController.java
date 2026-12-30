package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.dto.ReciboCreateDTO;
import com.api.aluguelsocial.models.dto.ReciboDTO;
import com.api.aluguelsocial.models.dto.ReciboUpdateDTO;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.services.ReciboService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DateTimeException;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/recibos")
public class ReciboController {

    private final ReciboService reciboService;

    @GetMapping
    public ResponseEntity<PageResponse<ReciboDTO>> listarRecibosPaginados(
            @RequestParam(required = false) String nomeCompleto,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) String referencia,
            Pageable pageable) {

        return ResponseEntity.ok(
                reciboService.listarRecibosPaginados(
                        nomeCompleto, cpf, referencia  == null ? null : converterReferencia(referencia), pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReciboDTO> listarReciboPorId (@PathVariable UUID id){
        return ResponseEntity.status(HttpStatus.OK).body(reciboService.listarReciboPorId(id));
    }

    @GetMapping("/beneficiario/{id}")
    public ResponseEntity<List<ReciboDTO>> listarRecibosDeBeneficiario (@PathVariable("id") Long beneficiarioId){
        return ResponseEntity.status(HttpStatus.OK).body(reciboService.listarRecibosBeneficiario(beneficiarioId));
    }

    @PostMapping
    public ResponseEntity<Void> gerarReciboIndividual(@RequestBody @Valid ReciboCreateDTO dto){
        reciboService.gerarReciboIndividual(dto);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PostMapping("/lote/{referencia}")
    public ResponseEntity<Void> gerarLoteRecibo(@PathVariable YearMonth referencia){
        reciboService.gerarLoteDeRecibos(referencia);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarRecibo(@PathVariable UUID id, @RequestBody @Valid ReciboUpdateDTO dto){
        reciboService.atualizarRecibo(id, dto);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarReciboPorId(@PathVariable UUID id){
        reciboService.deletarReciboPorId(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/referencia/{referencia}")
    public ResponseEntity<Void> deletarRecibosPorReferencia(@PathVariable String referencia) {

        reciboService.deletarRecibosPorReferencia(converterReferencia(referencia));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/beneficiario/{beneficiarioId}")
    public ResponseEntity<Void> deletarRecibosPorBeneficiario(@PathVariable Long beneficiarioId){
        reciboService.deletarRecibosPorBeneficiario(beneficiarioId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    private YearMonth converterReferencia(String referencia) {
        try {
            return YearMonth.parse(referencia);
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException("Referência inválida. Use yyyy-MM.", exception);
        }
    }
}
