package com.api.aluguelsocial.services;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.models.dto.BeneficiarioCreateDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioDTO;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@RequiredArgsConstructor
@Service
public class BeneficiarioService {
    private final BeneficiarioRepository beneficiarioRepository;

    @Transactional(readOnly = true)
    public PageResponse<BeneficiarioDTO> listarBeneficiariosPaginados(String nomeCompleto, String cpf, Pageable pageable) {

        Page<Beneficiario> page;

        if (cpf != null && !cpf.isBlank()) {
            page = beneficiarioRepository.findByCpf(cpf, pageable);
        } else if (nomeCompleto != null && !nomeCompleto.isBlank()) {
            page = beneficiarioRepository.findByNomeCompletoContainingIgnoreCase(nomeCompleto, pageable);
        } else {
            page = beneficiarioRepository.findAll(pageable);
        }

        return new PageResponse<>(
                page.getContent().stream().map(BeneficiarioDTO::fromEntity).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public BeneficiarioDTO listarBeneficiarioPorId(Long id) {
        return beneficiarioRepository.findById(id)
                .map(BeneficiarioDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiário(a) não encontrado(a)."));
    }

    @Transactional
    public void inserirBeneficiario(BeneficiarioCreateDTO dto) {
        Beneficiario novoBeneficiario = new Beneficiario();

        if (dto.nomeCompleto() != null && !dto.nomeCompleto().isBlank()) {
            novoBeneficiario.setNomeCompleto(dto.nomeCompleto());
        }
        if (dto.cpf() != null && !dto.cpf().isBlank()) {
            if (beneficiarioRepository.existsByCpf(dto.cpf())) {
                throw new IllegalArgumentException("CPF já existente.");
            }
            novoBeneficiario.setCpf(dto.cpf());
        }
        if (dto.endereco() != null) {
            novoBeneficiario.setEndereco(dto.endereco());
        }
        if (dto.contato() != null) {
            novoBeneficiario.setContato(dto.contato());
        }


        novoBeneficiario.setCriadoEm(LocalDate.now());
        novoBeneficiario.setAtualizadoEm(LocalDate.now());

        beneficiarioRepository.save(novoBeneficiario);

    }

    @Transactional
    public void atualizarBeneficiario(Long id, BeneficiarioDTO dto) {

        Beneficiario beneficiario = beneficiarioRepository
                .findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Beneficiario não encontrado."));

        if (dto.nomeCompleto() != null && !dto.nomeCompleto().isBlank()) {
            beneficiario.setNomeCompleto(dto.nomeCompleto());
        }
        if (dto.cpf() != null && !dto.cpf().isBlank()) {
            if (beneficiarioRepository.existsByCpf(dto.cpf())) {
                throw new IllegalArgumentException("CPF já existente.");
            }
            beneficiario.setCpf(dto.cpf());
        }
        if (dto.endereco() != null) {
            beneficiario.setEndereco(dto.endereco());
        }
        if (dto.contato() != null) {
            beneficiario.setContato(dto.contato());
        }

        beneficiario.setAtualizadoEm(LocalDate.now());

    }

    public void deletarBeneficiario(Long id) {
        Beneficiario beneficiario = beneficiarioRepository
                .findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Beneficiario não encontrado."));
        beneficiarioRepository.deleteById(id);
    }

    public Long quantidadeBeneficiarios() {
        return beneficiarioRepository.count();
    }
}
