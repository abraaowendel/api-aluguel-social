package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultaDocumentosService {
    private final ReciboRepository reciboRepository;

    public DadosReciboDocumento individual(YearMonth referencia, Long beneficiarioId) {
        return reciboRepository.findByReferenciaAndBeneficiarioId(referencia, beneficiarioId)
                .map(DadosReciboDocumento::from)
                .orElseThrow(() -> new ResourceNotFoundException("Recibo não encontrado nessa competência."));
    }

    public List<DadosReciboDocumento> porReferencia(YearMonth referencia) {
        Collator collation = Collator.getInstance(Locale.forLanguageTag("pt-BR"));
        collation.setStrength(Collator.PRIMARY);
        Comparator<DadosReciboDocumento> ordem = Comparator.comparing(DadosReciboDocumento::nome, collation)
                .thenComparing(DadosReciboDocumento::beneficiarioId);
        return reciboRepository.buscarParaDocumentos(referencia).stream()
                .map(DadosReciboDocumento::from).sorted(ordem).toList();
    }
}
