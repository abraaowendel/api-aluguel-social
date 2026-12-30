package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ProcessoWordGeneratorTest {
    @Test
    void contaMesesInclusivosAteDezembro() {
        assertEquals(12, ProcessoWordGenerator.quantidadeParcelas(LocalDate.of(2026, 1, 31)));
        assertEquals(10, ProcessoWordGenerator.quantidadeParcelas(LocalDate.of(2026, 3, 15)));
        assertEquals(1, ProcessoWordGenerator.quantidadeParcelas(LocalDate.of(2026, 12, 1)));
    }

    @Test
    void preencheModeloSemMarcadoresPendentes() throws Exception {
        var b = new Beneficiario();
        b.setNomeCompleto("Maria Silva");
        b.setCpf("123.456.789-01");
        b.setValorAutorizado(new BigDecimal("200.00"));
        b.setDadosBancarios(new DadosBancarios("Banco", "123", "456"));
        byte[] bytes = new ProcessoWordGenerator().gerar(b, LocalDate.of(2026, 3, 15));
        try (var doc = new XWPFDocument(new ByteArrayInputStream(bytes));
             var extrator = new XWPFWordExtractor(doc)) {
            String texto = extrator.getText();
            assertTrue(texto.contains("Maria Silva"));
            assertTrue(texto.contains("2.000,00"));
            assertTrue(texto.contains("março a dezembro"));
            assertFalse(texto.contains("{{"));
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "testarWordPdf", matches = "true")
    void wordConsegueAbrirProcesso() throws Exception {
        var b = new Beneficiario();
        b.setNomeCompleto("Maria Silva");
        b.setCpf("123.456.789-01");
        b.setValorAutorizado(new BigDecimal("200.00"));
        b.setDadosBancarios(new DadosBancarios("Banco", "123", "456"));
        byte[] docx = new ProcessoWordGenerator().gerar(b, LocalDate.of(2026, 3, 15));
        try (var pdf = Loader.loadPDF(new WordPdfConverter().converter(docx))) {
            assertTrue(new PDFTextStripper().getText(pdf).contains("Maria Silva"));
        }
    }
}
