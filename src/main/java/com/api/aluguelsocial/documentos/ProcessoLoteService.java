package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
@RequiredArgsConstructor
public class ProcessoLoteService {
    private final BeneficiarioRepository beneficiarioRepository;
    private final ProcessoWordGenerator generator;

    @Transactional(readOnly = true)
    public byte[] gerar(List<Long> ids) throws IOException {
        if (ids == null || ids.isEmpty()) throw new IllegalArgumentException("Informe beneficiários.");
        var unicos = new LinkedHashSet<>(ids);
        var encontrados = beneficiarioRepository.findAllById(unicos);
        if (encontrados.size() != unicos.size()) {
            throw new ResourceNotFoundException("Um ou mais beneficiários não foram encontrados.");
        }
        var porId = new java.util.HashMap<Long, com.api.aluguelsocial.models.entities.Beneficiario>();
        encontrados.forEach(b -> porId.put(b.getId(), b));
        var out = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(out)) {
            for (Long id : unicos) {
                var b = porId.get(id);
                if (b.getCriadoEm() == null) {
                    throw new IllegalArgumentException("Beneficiário sem data de cadastro: " + id);
                }
                String nome = b.getNomeCompleto().replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", " ")
                        .replaceAll("\\s+", " ").trim().replaceAll("[. ]+$", "");
                String data = b.getCriadoEm().format(java.time.format.DateTimeFormatter.ofPattern("MM.dd.uuuu"));
                zip.putNextEntry(new ZipEntry(data + "- Solicitação de Aluguel Social - " + nome + " (" + id + ").docx"));
                zip.write(generator.gerar(b, b.getCriadoEm()));
                zip.closeEntry();
            }
        }
        return out.toByteArray();
    }
}
