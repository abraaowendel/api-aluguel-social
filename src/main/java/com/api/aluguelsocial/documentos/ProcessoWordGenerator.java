package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.models.entities.Beneficiario;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class ProcessoWordGenerator {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    public byte[] gerar(Beneficiario beneficiario, LocalDate inicio) throws IOException {
        int parcelas = quantidadeParcelas(inicio);
        BigDecimal total = beneficiario.getValorAutorizado().multiply(BigDecimal.valueOf(parcelas));
        var moeda = NumberFormat.getNumberInstance(BR);
        moeda.setMinimumFractionDigits(2);
        moeda.setMaximumFractionDigits(2);
        var banco = beneficiario.getDadosBancarios();
        Map<String, String> campos = new HashMap<>();
        campos.put("dia", String.valueOf(inicio.getDayOfMonth()));
        campos.put("mês_por_extenso", inicio.format(DateTimeFormatter.ofPattern("MMMM", BR)));
        campos.put("mês_inicio", inicio.format(DateTimeFormatter.ofPattern("MMMM", BR)));
        campos.put("ano", String.valueOf(inicio.getYear()));
        campos.put("nome_beneficiario", beneficiario.getNomeCompleto());
        campos.put("cpf", beneficiario.getCpf());
        campos.put("valor_total_contrato", moeda.format(total));
        campos.put("valor_total_contrato_por_extenso", ValorPorExtenso.escrever(total));
        campos.put("valor_parcela", moeda.format(beneficiario.getValorAutorizado()));
        campos.put("valor_parcela_por_extenso", ValorPorExtenso.escrever(beneficiario.getValorAutorizado()));
        campos.put("banco", banco == null ? "" : texto(banco.getBanco()));
        campos.put("agencia", banco == null ? "" : texto(banco.getAgencia()));
        campos.put("conta", banco == null ? "" : texto(banco.getNumeroConta()));
        try (var in = new ClassPathResource("modelos/processo.docx").getInputStream();
             var doc = new XWPFDocument(in); var out = new ByteArrayOutputStream()) {
            ReciboWordGenerator.preencher(doc, campos);
            doc.write(out);
            return out.toByteArray();
        }
    }

    static int quantidadeParcelas(LocalDate inicio) {
        return (int) ChronoUnit.MONTHS.between(inicio.withDayOfMonth(1),
                LocalDate.of(inicio.getYear(), 12, 1)) + 1;
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
