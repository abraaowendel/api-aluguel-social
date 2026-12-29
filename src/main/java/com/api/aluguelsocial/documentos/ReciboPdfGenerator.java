package com.api.aluguelsocial.documentos;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReciboPdfGenerator {
    private final ReciboWordGenerator word;
    private final WordPdfConverter conversor;

    public byte[] gerar(List<DadosReciboDocumento> recibos) throws IOException {
        return conversor.converter(word.gerar(recibos));
    }
}
