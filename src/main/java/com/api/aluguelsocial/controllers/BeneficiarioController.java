package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.models.dto.BeneficiarioCreateDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioDTO;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.services.BeneficiarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioService beneficiarioService;

    @GetMapping
    public ResponseEntity<PageResponse<BeneficiarioDTO>> listarBeneficiariosPaginados(String nomeCompleto, String cpf, Pageable pageable) {
        return ResponseEntity.status(HttpStatus.OK).
                body(beneficiarioService.listarBeneficiariosPaginados(nomeCompleto, cpf, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficiarioDTO> listarBeneficiarioPorId(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(beneficiarioService.listarBeneficiarioPorId(id));
    }

    @GetMapping("/quantidade")
    public ResponseEntity<Long> quantidadeBeneficiarios() {
        return ResponseEntity.status(HttpStatus.OK).body(beneficiarioService.quantidadeBeneficiarios());
    }


    @PostMapping
    public ResponseEntity<Void> inserirBeneficiario(@RequestBody BeneficiarioCreateDTO dto){
        beneficiarioService.inserirBeneficiario(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarBeneficiario(@PathVariable Long id, @RequestBody BeneficiarioDTO dto){
        beneficiarioService.atualizarBeneficiario(id, dto);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarBeneficiario(@PathVariable Long id){
        beneficiarioService.deletarBeneficiario(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
