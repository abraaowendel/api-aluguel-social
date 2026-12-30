package com.api.aluguelsocial.documentos;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProcessoLoteServiceTest {
    @Test
    void geraUmDocxPorBeneficiarioSemDuplicarIds() throws Exception {
        var repository = mock(BeneficiarioRepository.class);
        var b = new Beneficiario();
        b.setId(7L);
        b.setNomeCompleto("Maria Silva");
        b.setCpf("123.456.789-01");
        b.setCriadoEm(LocalDate.of(2026, 3, 15));
        b.setValorAutorizado(new BigDecimal("200.00"));
        when(repository.findAllById(any())).thenReturn(List.of(b));
        byte[] bytes = new ProcessoLoteService(repository, new ProcessoWordGenerator()).gerar(List.of(7L, 7L));
        try (var zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            assertTrue(zip.getNextEntry().getName().endsWith(".docx"));
            assertTrue(zip.readAllBytes().length > 0);
            assertNull(zip.getNextEntry());
        }
    }
}
