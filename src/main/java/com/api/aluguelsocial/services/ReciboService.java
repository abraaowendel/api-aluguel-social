package com.api.aluguelsocial.services;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.dto.ReciboCreateDTO;
import com.api.aluguelsocial.models.dto.ReciboDTO;
import com.api.aluguelsocial.models.dto.ReciboUpdateDTO;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReciboService {

    private final ReciboRepository reciboRepository;
    private final BeneficiarioRepository beneficiarioRepository;

    @Transactional(readOnly = true)
    public PageResponse<ReciboDTO> listarRecibosPaginados(String nomeCompleto, String cpf, YearMonth referencia, Pageable pageable) {
        Page<Recibo> page;

        if (nomeCompleto != null && !nomeCompleto.isBlank()) {
            page = reciboRepository.findByBeneficiarioNomeCompleto(nomeCompleto, pageable);
        } else if (cpf != null && !cpf.isBlank()) {
            page = reciboRepository.findByBeneficiarioCpf(cpf, pageable);
        } else if (referencia != null) {
            page = reciboRepository.findAllByReferencia(referencia, pageable);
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

    @Transactional(readOnly = true)
    public ReciboDTO listarReciboPorId(UUID id) {
        return reciboRepository.findById(id)
                .map(ReciboDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Recibo não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<ReciboDTO> listarRecibosBeneficiario(Long beneficiarioId) {

        if (!beneficiarioRepository.existsById(beneficiarioId)) {
            throw new ResourceNotFoundException("Beneficiário não encontrado.");
        }

        return reciboRepository
                .findAllByBeneficiarioId(beneficiarioId)
                .stream()
                .map(ReciboDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void gerarReciboIndividual(@Valid ReciboCreateDTO dto) {

        if (dto.beneficiario() == null || dto.referencia() == null) {
            throw new IllegalArgumentException("Beneficiário e referência são obrigatórios.");
        }

        Long beneficiarioId = dto.beneficiario().id();
        if (reciboRepository.existsByReferenciaAndBeneficiarioId(
                dto.referencia(), beneficiarioId)) {
            throw new IllegalArgumentException(
                    "Já existe um recibo desse beneficiário com essa referência."
            );
        }

        Beneficiario beneficiario = beneficiarioRepository.findById(beneficiarioId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Beneficiário não encontrado."
                ));

        if(beneficiario.getStatus().equals(Status.INATIVO)){
            throw new IllegalArgumentException("Beneficário inativo não pode gerar recibo.");
        }

        Recibo novoRecibo = new Recibo();
        novoRecibo.setReferencia(dto.referencia());
        novoRecibo.setBeneficiario(beneficiario);
        novoRecibo.setValor(beneficiario.getValorAutorizado());

        reciboRepository.save(novoRecibo);
    }

    @Transactional
    public void gerarLoteDeRecibos(YearMonth referencia) {
        List<Beneficiario> beneficiarios = beneficiarioRepository.findAllByStatus(Status.ATIVO).stream().toList();
        List<Recibo> recibos = new ArrayList<>();
        if(!beneficiarios.isEmpty()){
            beneficiarios.forEach(beneficiario -> {
                if (reciboRepository.existsByReferenciaAndBeneficiarioId(
                        referencia, beneficiario.getId())) {
                    return;
                }
                Recibo recibo = new Recibo();
                recibo.setBeneficiario(beneficiario);
                recibo.setReferencia(referencia);
                recibo.setValor(beneficiario.getValorAutorizado());
                recibos.add(recibo);
            });
            if(!recibos.isEmpty()){
                reciboRepository.saveAll(recibos);
            }
        }
    }

    @Transactional
    public void atualizarRecibo(UUID id, @Valid ReciboUpdateDTO dto) {

        Recibo recibo = reciboRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recibo não encontrado."
                ));


        if (dto.referencia() != null) {

            boolean referenciaDuplicada =
                    reciboRepository.existsByReferenciaAndBeneficiarioId(
                            dto.referencia(),
                            recibo.getBeneficiario().getId()
                    );

            if (referenciaDuplicada && !recibo.getReferencia().equals(dto.referencia())) {
                throw new IllegalArgumentException(
                        "Já existe um recibo desse beneficiário com essa referência."
                );
            }

            recibo.setReferencia(dto.referencia());
        }

        if (dto.valor() != null) {
            if (dto.valor().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "Valor deve ser positivo."
                );
            }
            recibo.setValor(dto.valor());
        }
    }

    public void deletarReciboPorId(UUID id) {
        Recibo recibo = reciboRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recibo não encontrado."));

        reciboRepository.deleteById(id);
    }

    @Transactional
    public void deletarRecibosPorReferencia(YearMonth referencia) {
        reciboRepository.excluirPorReferencia(referencia);
    }

    @Transactional
    public void deletarRecibosPorBeneficiario(Long beneficiarioId) {
        reciboRepository.excluirPorBeneficiario(beneficiarioId);
    }


}
