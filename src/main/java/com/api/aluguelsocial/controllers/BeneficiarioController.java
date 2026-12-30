package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.models.dto.BeneficiarioCreateDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioUpdateStatusDTO;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.services.BeneficiarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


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

    @PostMapping
    public ResponseEntity<byte[]> inserirBeneficiario(@RequestBody @Valid BeneficiarioCreateDTO dto) throws IOException {
        byte[] processo = beneficiarioService.inserirBeneficiario(dto);
        String nome = dto.nomeCompleto().replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ").trim();
        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(LocalDate.now().format(DateTimeFormatter.ofPattern("MM.dd.uuuu")) +
                                "- Solicitação de Aluguel Social - " + nome + ".docx", StandardCharsets.UTF_8)
                        .build().toString())
                .body(processo);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizarBeneficiario(@PathVariable Long id, @RequestBody @Valid BeneficiarioDTO dto){
        beneficiarioService.atualizarBeneficiario(id, dto);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Void> atualizarStatusBeneficiario(@PathVariable Long id, @RequestBody @Valid BeneficiarioUpdateStatusDTO dto){
        beneficiarioService.atualizarStatusBeneficiario(id, dto);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarBeneficiario(@PathVariable Long id){
        beneficiarioService.deletarBeneficiario(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
