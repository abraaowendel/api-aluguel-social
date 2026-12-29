package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DocumentoService {
    private final ConsultaDocumentosService consulta;
    private final ReciboWordGenerator word;
    private final ReciboPdfGenerator pdf;
    private final ListaGenerator listas;

    public Arquivo recibo(YearMonth referencia, Long beneficiarioId, String formato) throws Exception {
        var dados = consulta.individual(referencia, beneficiarioId);
        return recibos(List.of(dados), formato, nomeArquivo(referencia, "Recibo -") + " - " + nomeSeguro(dados.nome()));
    }

    public Arquivo lote(YearMonth referencia, String formato) throws Exception {
        var dados = consulta.porReferencia(referencia);
        if (dados.isEmpty()) throw new ResourceNotFoundException("Nenhum recibo nessa competência.");
        return recibos(dados, formato, nomeArquivo(referencia, "Recibos -"));
    }

    private Arquivo recibos(List<DadosReciboDocumento> dados, String formato, String nome) throws Exception {
        String tipo = formato.toLowerCase(Locale.ROOT);
        if (!tipo.equals("docx") && !tipo.equals("pdf")) {
            throw new IllegalArgumentException("Formato de recibo deve ser docx ou pdf.");
        }
        if (tipo.equals("docx")) {
            return new Arquivo(word.gerar(dados), "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    nome + ".docx");
        }
        return new Arquivo(pdf.gerar(dados), "application/pdf", nome + ".pdf");
    }

    public Arquivo lista(YearMonth referencia, String formato) throws Exception {
        String tipo = formato.toLowerCase(Locale.ROOT);
        if (!tipo.equals("pdf") && !tipo.equals("xlsx")) {
            throw new IllegalArgumentException("Formato de lista deve ser pdf ou xlsx.");
        }
        var dados = consulta.porReferencia(referencia);
        String nome = nomeArquivo(referencia, "LISTA");
        if (tipo.equals("pdf")) {
            return new Arquivo(listas.pdf(referencia, dados), "application/pdf", nome + ".pdf");
        }
        return new Arquivo(listas.excel(referencia, dados),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", nome + ".xlsx");
    }

    public record Arquivo(byte[] conteudo, String tipo, String nome) {}

    static String nomeArquivo(YearMonth referencia, String documento) {
        String mes = referencia.format(DateTimeFormatter.ofPattern("MMMM uuuu", Locale.forLanguageTag("pt-BR")))
                .toUpperCase(Locale.forLanguageTag("pt-BR"));
        return String.format(Locale.ROOT, "%02d - %s %s", referencia.getMonthValue(), documento, mes);
    }

    static String nomeSeguro(String nome) {
        if (nome == null) return "Beneficiário";
        String seguro = nome.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ")
                .replaceAll("\\s+", " ").trim().replaceAll("[. ]+$", "");
        return seguro.isBlank() ? "Beneficiário" : seguro;
    }
}
