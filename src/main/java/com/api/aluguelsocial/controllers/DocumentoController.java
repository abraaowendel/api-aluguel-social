package com.api.aluguelsocial.controllers;

import com.api.aluguelsocial.documentos.DocumentoService;
import com.api.aluguelsocial.documentos.ProcessoLoteService;
import com.api.aluguelsocial.models.dto.ProcessosLoteDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DateTimeException;
import java.time.YearMonth;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
public class DocumentoController {
    private final DocumentoService documentos;
    private final ProcessoLoteService processos;

    @PostMapping("/processos")
    public ResponseEntity<byte[]> processos(@RequestBody @Valid ProcessosLoteDTO dto) throws java.io.IOException {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("Processos de Aluguel Social.zip", StandardCharsets.UTF_8).build().toString())
                .body(processos.gerar(dto.beneficiarioIds()));
    }

    @GetMapping("/recibos")
    public ResponseEntity<byte[]> lote(@RequestParam String referencia,
            @RequestParam(defaultValue = "pdf") String formato) throws Exception {
        return download(documentos.lote(competencia(referencia), formato));
    }

    @GetMapping("/recibos/beneficiario/{id}")
    public ResponseEntity<byte[]> individual(@PathVariable Long id, @RequestParam String referencia,
            @RequestParam(defaultValue = "pdf") String formato) throws Exception {
        return download(documentos.recibo(competencia(referencia), id, formato));
    }

    @GetMapping("/lista")
    public ResponseEntity<byte[]> lista(@RequestParam String referencia,
            @RequestParam(defaultValue = "xlsx") String formato) throws Exception {
        return download(documentos.lista(competencia(referencia), formato));
    }

    private YearMonth competencia(String valor) {
        try {
            return YearMonth.parse(valor);
        } catch (DateTimeException ex) {
            throw new IllegalArgumentException("Referência inválida. Use yyyy-MM.", ex);
        }
    }

    private ResponseEntity<byte[]> download(DocumentoService.Arquivo arquivo) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(arquivo.tipo()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(arquivo.nome(), StandardCharsets.UTF_8).build().toString())
                .body(arquivo.conteudo());
    }
}
