package com.api.aluguelsocial.services;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.dto.ReciboDTO;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReciboService {

    private final ReciboRepository reciboRepository;
    private final BeneficiarioRepository beneficiarioRepository;

    public PageResponse<ReciboDTO> listarRecibosPaginados(String nomeCompleto, String cpf, LocalDate referencia, Pageable pageable) {
        Page<Recibo> page;

        if (nomeCompleto != null && !nomeCompleto.isBlank()) {
            page = reciboRepository.findByNomeCompleto(nomeCompleto, pageable);
        } else if (cpf != null && !cpf.isBlank()) {
            page = reciboRepository.findByCpf(cpf, pageable);
        } else if (referencia != null) {
            page = reciboRepository.findByReferencia(referencia, pageable);
        } else {
            page = reciboRepository.findAll(pageable);
        }

        return new PageResponse<>(
                page.getContent().stream().map(ReciboDTO::fromEntity).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );

    }

    public ReciboDTO listarReciboPorId(UUID id) {
        return reciboRepository.findById(id)
                .map(ReciboDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Recibo não encontrado."));
    }

    public List<ReciboDTO> listarRecibosBeneficiario(Long beneficiarioId) {

        Beneficiario beneficiario = beneficiarioRepository
                .findById(beneficiarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Beneficiário não encontrado."
                ));

        return reciboRepository
                .findAllByBeneficiario(beneficiario)
                .stream()
                .map(ReciboDTO::fromEntity)
                .toList();
    }


}
