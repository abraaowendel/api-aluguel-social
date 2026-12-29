package com.api.aluguelsocial.documentos;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class ListaGenerator {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private final ExcelPdfConverter conversor;

    private String titulo(YearMonth referencia) {
        return "BENEFICIÁRIOS DO ALUGUEL SOCIAL - " + referencia
                .format(DateTimeFormatter.ofPattern("MMMM 'DE' uuuu", BR)).toUpperCase(BR);
    }

    public byte[] excel(YearMonth referencia, List<DadosReciboDocumento> dados) throws IOException {
        try (var in = new ClassPathResource("modelos/lista.xlsx").getInputStream();
             var wb = new XSSFWorkbook(in); var out = new ByteArrayOutputStream()) {
            var sheet = wb.getSheetAt(0);
            sheet.getRow(0).getCell(0).setCellValue("   " + titulo(referencia));
            var modelo = sheet.getRow(2);
            var estilos = new CellStyle[6];
            for (int c = 0; c < estilos.length; c++) estilos[c] = modelo.getCell(c).getCellStyle();
            float altura = modelo.getHeightInPoints();
            // O modelo contém uma linha de exemplo e células formatadas antigas.
            // Limpar as linhas de dados evita que exemplos apareçam na exportação.
            for (int r = sheet.getLastRowNum(); r >= 2; r--) {
                var row = sheet.getRow(r);
                if (row != null) sheet.removeRow(row);
            }
            for (int i = 0; i < dados.size(); i++) {
                var d = dados.get(i);
                var row = sheet.createRow(i + 2);
                row.setHeightInPoints(altura);
                String[] valores = {String.valueOf(i + 1), d.nome(), d.cpf(),
                        d.logradouro(), d.numero() == null || d.numero().isBlank() ? "S/N" : d.numero(), d.bairro()};
                for (int c = 0; c < estilos.length; c++) {
                    var cell = row.createCell(c);
                    cell.setCellStyle(estilos[c]);
                    if (c == 0) cell.setCellValue(i + 1);
                    else cell.setCellValue(valores[c] == null ? "" : valores[c].toUpperCase(BR));
                }
            }
            sheet.setAutoFilter(new CellRangeAddress(1, Math.max(2, dados.size() + 1), 0, 5));
            wb.setPrintArea(0, 0, 5, 0, Math.max(2, dados.size() + 1));
            sheet.setRepeatingRows(new CellRangeAddress(0, 1, -1, -1));
            sheet.setFitToPage(true);
            sheet.getPrintSetup().setFitWidth((short) 1);
            sheet.getPrintSetup().setFitHeight((short) 0);
            wb.write(out);
            return out.toByteArray();
        }
    }

    public byte[] pdf(YearMonth referencia, List<DadosReciboDocumento> dados) throws IOException {
        return conversor.converter(excel(referencia, dados));
    }
}
