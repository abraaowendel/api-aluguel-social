package com.api.aluguelsocial.documentos;

import org.apache.poi.xwpf.usermodel.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class ReciboWordGenerator {
    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final Pattern MARCADOR = Pattern.compile("\\{\\{([\\p{L}_]+)\\}\\}|\\{(numero)\\}");

    public byte[] gerar(List<DadosReciboDocumento> recibos) throws IOException {
        if (recibos.isEmpty()) throw new IllegalArgumentException("Nenhum recibo informado.");
        try (XWPFDocument destino = abrirModelo(); var out = new ByteArrayOutputStream()) {
            preencher(destino, campos(recibos.get(0)));
            for (int i = 1; i < recibos.size(); i++) {
                destino.createParagraph().createRun().addBreak(BreakType.PAGE);
                try (XWPFDocument pagina = abrirModelo()) {
                    // O Word atribui nomes únicos aos bookmarks. Removê-los da cópia
                    // evita IDs repetidos na exportação do lote para PDF.
                    removerMarcadoresInternos(pagina);
                    preencher(pagina, campos(recibos.get(i)));
                    // O modelo contém parágrafos e uma tabela. O cabeçalho é compartilhado.
                    for (IBodyElement elemento : pagina.getBodyElements()) {
                        if (elemento instanceof XWPFParagraph p) {
                            destino.createParagraph().getCTP().set(p.getCTP());
                        } else if (elemento instanceof XWPFTable tabela) {
                            destino.createTable().getCTTbl().set(tabela.getCTTbl());
                        } else {
                            throw new IOException("Elemento do modelo não suportado: " + elemento.getClass());
                        }
                    }
                }
            }
            destino.write(out);
            return out.toByteArray();
        }
    }

    private XWPFDocument abrirModelo() throws IOException {
        try (var in = new ClassPathResource("modelos/recibo.docx").getInputStream()) {
            return new XWPFDocument(in);
        }
    }

    private void removerMarcadoresInternos(XWPFDocument doc) {
        try (var cursor = doc.getDocument().getBody().newCursor()) {
            cursor.selectPath("declare namespace w='http://schemas.openxmlformats.org/wordprocessingml/2006/main'; " +
                    ".//w:bookmarkStart | .//w:bookmarkEnd");
            while (cursor.toNextSelection()) cursor.removeXml();
        }
    }

    private Map<String, String> campos(DadosReciboDocumento d) {
        NumberFormat numero = NumberFormat.getNumberInstance(BR);
        numero.setGroupingUsed(true);
        numero.setMinimumFractionDigits(2);
        numero.setMaximumFractionDigits(2);
        numero.setRoundingMode(RoundingMode.HALF_UP);
        Map<String, String> campos = new HashMap<>();
        campos.put("nomeCompleto", texto(d.nome()));
        campos.put("cpf", texto(d.cpf()));
        campos.put("logradouro", texto(d.logradouro()));
        campos.put("numero", texto(d.numero()));
        campos.put("bairro", texto(d.bairro()));
        campos.put("banco", texto(d.banco()));
        campos.put("agencia", texto(d.agencia()));
        campos.put("conta", texto(d.conta()));
        campos.put("valor", numero.format(d.valor()));
        campos.put("valorPorExtenso", ValorPorExtenso.escrever(d.valor()));
        campos.put("referenciaMesPorExtenso", d.referencia().format(DateTimeFormatter.ofPattern("MMMM", BR)));
        campos.put("ano", String.valueOf(d.referencia().getYear()));
        return campos;
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }

    static void preencher(IBody body, Map<String, String> campos) {
        for (IBodyElement elemento : body.getBodyElements()) {
            if (elemento instanceof XWPFParagraph p) {
                substituir(p, campos);
            } else if (elemento instanceof XWPFTable tabela) {
                for (var linha : tabela.getRows()) {
                    for (var celula : linha.getTableCells()) preencher(celula, campos);
                }
            }
        }
    }

    private static void substituir(XWPFParagraph paragrafo, Map<String, String> campos) {
        List<XWPFRun> runs = new ArrayList<>();
        List<Integer> inicios = new ArrayList<>();
        StringBuilder texto = new StringBuilder();
        for (var run : paragrafo.getRuns()) {
            String trecho = run.getText(0);
            if (trecho != null && !trecho.isEmpty()) {
                inicios.add(texto.length());
                runs.add(run);
                texto.append(trecho);
            }
        }
        var matcher = MARCADOR.matcher(texto);
        List<int[]> ocorrencias = new ArrayList<>();
        List<String> valores = new ArrayList<>();
        while (matcher.find()) {
            String chave = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
            if (!campos.containsKey(chave)) throw new IllegalArgumentException("Marcador desconhecido: " + chave);
            ocorrencias.add(new int[] {matcher.start(), matcher.end()});
            valores.add(campos.get(chave));
        }
        // Substituir de trás para frente mantém os deslocamentos originais.
        for (int n = ocorrencias.size() - 1; n >= 0; n--) {
            int inicio = ocorrencias.get(n)[0], fim = ocorrencias.get(n)[1];
            int primeiro = indiceRun(inicios, inicio), ultimo = indiceRun(inicios, fim - 1);
            XWPFRun a = runs.get(primeiro), b = runs.get(ultimo);
            int inicioLocal = inicio - inicios.get(primeiro), fimLocal = fim - inicios.get(ultimo);
            if (primeiro == ultimo) {
                String atual = a.getText(0);
                a.setText(atual.substring(0, inicioLocal) + valores.get(n) + atual.substring(fimLocal), 0);
            } else {
                String prefixo = a.getText(0).substring(0, inicioLocal);
                String sufixo = b.getText(0).substring(fimLocal);
                a.setText(prefixo + valores.get(n), 0);
                for (int i = primeiro + 1; i < ultimo; i++) runs.get(i).setText("", 0);
                b.setText(sufixo, 0);
            }
        }
    }

    private static int indiceRun(List<Integer> inicios, int posicao) {
        for (int i = inicios.size() - 1; i >= 0; i--) if (inicios.get(i) <= posicao) return i;
        throw new IllegalArgumentException("Posição inválida no modelo.");
    }
}
