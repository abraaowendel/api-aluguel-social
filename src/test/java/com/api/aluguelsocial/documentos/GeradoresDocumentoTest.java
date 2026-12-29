package com.api.aluguelsocial.documentos;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GeradoresDocumentoTest {
    private final YearMonth referencia = YearMonth.of(2026, 3);

    private DadosReciboDocumento pessoa(long id, String nome) {
        return new DadosReciboDocumento(UUID.randomUUID(), id, nome, "000.000.000-00",
                "Rua das Flores", "12", "Centro", "Banco", "123", "456",
                new BigDecimal("200.50"), referencia);
    }

    @Test
    void preencheWordEGeraPdfEmLote() throws Exception {
        byte[] word = new ReciboWordGenerator().gerar(List.of(pessoa(1, "Ana Teste"), pessoa(2, "Bruno Teste")));
        try (var doc = new XWPFDocument(new ByteArrayInputStream(word));
             var extrator = new XWPFWordExtractor(doc)) {
            String texto = extrator.getText();
            assertTrue(texto.contains("Ana Teste"));
            assertTrue(texto.contains("Bruno Teste"));
            assertTrue(texto.contains("duzentos reais e cinquenta centavos"));
            assertFalse(texto.contains("{{"));
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "testarWordPdf", matches = "true")
    void exportaOReciboWordParaPdf() throws Exception {
        byte[] pdf = new ReciboPdfGenerator(new ReciboWordGenerator(), new WordPdfConverter())
                .gerar(List.of(pessoa(1, "Ana Teste"), pessoa(2, "Bruno Teste")));
        try (var doc = Loader.loadPDF(pdf)) {
            assertEquals(2, doc.getNumberOfPages(), "O modelo deve produzir um recibo por página.");
            assertTrue(new PDFTextStripper().getText(doc).contains("Bruno Teste"));
        }
    }

    @Test
    void geraListas() throws Exception {
        var gerador = new ListaGenerator(new ExcelPdfConverter());
        var pessoas = List.of(pessoa(87, "Ana Teste"), pessoa(42, "Bruno Teste"));
        try (var wb = new XSSFWorkbook(new ByteArrayInputStream(gerador.excel(referencia, pessoas)))) {
            var sheet = wb.getSheetAt(0);
            assertEquals("ANA TESTE", sheet.getRow(2).getCell(1).getStringCellValue());
            assertEquals("BRUNO TESTE", sheet.getRow(3).getCell(1).getStringCellValue());
            assertEquals(1, (int) sheet.getRow(2).getCell(0).getNumericCellValue());
            assertEquals(2, (int) sheet.getRow(3).getCell(0).getNumericCellValue());
            assertEquals("RUA DAS FLORES", sheet.getRow(2).getCell(3).getStringCellValue());
            assertEquals("12", sheet.getRow(2).getCell(4).getStringCellValue());
            assertEquals("CENTRO", sheet.getRow(2).getCell(5).getStringCellValue());
            assertTrue(wb.getPrintArea(0).contains("$F$"));
            assertNull(sheet.getRow(4), "O exemplo do modelo não deve aparecer na lista.");
        }
    }

    @Test
    @EnabledIfSystemProperty(named = "testarExcelPdf", matches = "true")
    void exportaListaExcelParaPdf() throws Exception {
        var gerador = new ListaGenerator(new ExcelPdfConverter());
        var pessoas = List.of(pessoa(1, "Ana Teste"), pessoa(2, "Bruno Teste"));
        try (var pdf = Loader.loadPDF(gerador.pdf(referencia, pessoas))) {
            String texto = new PDFTextStripper().getText(pdf);
            assertTrue(texto.contains("ANA TESTE"));
            assertTrue(texto.contains("BRUNO TESTE"));
            assertTrue(texto.contains("RUA DAS FLORES"));
            assertTrue(texto.contains("CENTRO"));
        }
    }

    @Test
    void nomeiaArquivosPorCompetencia() {
        assertEquals("03 - LISTA MARÇO 2026", DocumentoService.nomeArquivo(referencia, "LISTA"));
        assertEquals("03 - Recibos - MARÇO 2026", DocumentoService.nomeArquivo(referencia, "Recibos -"));
        assertEquals("12 - LISTA DEZEMBRO 2026", DocumentoService.nomeArquivo(YearMonth.of(2026, 12), "LISTA"));
        assertEquals("Ana Maria de Souza", DocumentoService.nomeSeguro("  Ana Maria de Souza  "));
        assertEquals("Ana Maria", DocumentoService.nomeSeguro("Ana / Maria"));
    }

    @Test
    void escreveValores() {
        assertEquals("zero reais", ValorPorExtenso.escrever(BigDecimal.ZERO));
        assertEquals("um real e um centavo", ValorPorExtenso.escrever(new BigDecimal("1.01")));
        assertEquals("mil reais", ValorPorExtenso.escrever(new BigDecimal("1000")));
        assertEquals("um milhão de reais", ValorPorExtenso.escrever(new BigDecimal("1000000")));
    }
}
