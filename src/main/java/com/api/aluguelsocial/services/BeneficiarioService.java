package com.api.aluguelsocial.services;

import com.api.aluguelsocial.exceptions.ResourceNotFoundException;
import com.api.aluguelsocial.models.dto.BeneficiarioCreateDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioDTO;
import com.api.aluguelsocial.models.dto.BeneficiarioUpdateStatusDTO;
import com.api.aluguelsocial.models.dto.PageResponse;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import com.api.aluguelsocial.models.entities.Endereco;
import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.models.enums.Status;
import com.api.aluguelsocial.repositories.BeneficiarioRepository;
import com.api.aluguelsocial.repositories.ReciboRepository;
import com.api.aluguelsocial.documentos.ProcessoWordGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
@Service
public class BeneficiarioService {

    private final BeneficiarioRepository beneficiarioRepository;
    private final ReciboRepository reciboRepository;
    private final ProcessoWordGenerator processoWordGenerator;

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

    @Transactional(readOnly = true)
    public Long quantidadeBeneficiarios() {
        return beneficiarioRepository.count();
    }

    @Transactional(rollbackFor = IOException.class)
    public byte[] inserirBeneficiario(BeneficiarioCreateDTO dto) throws IOException {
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
            Endereco endereco = new Endereco();
            endereco.setBairro(dto.endereco().getBairro());
            endereco.setLogradouro(dto.endereco().getLogradouro());
            endereco.setNumero(dto.endereco().getNumero() != null && !dto.endereco().getNumero().isBlank() ? dto.endereco().getNumero() : "S/N");
            novoBeneficiario.setEndereco(endereco);
        }
        if(dto.dadosBancarios() != null){
            if(beneficiarioRepository.existsByDadosBancarios(dto.dadosBancarios())){
                throw new IllegalArgumentException("Conta Bancaria já cadastrada.");
            }
            DadosBancarios dadosBancarios = new DadosBancarios();
            dadosBancarios.setAgencia(dto.dadosBancarios().getAgencia());
            dadosBancarios.setBanco(dto.dadosBancarios().getBanco());
            dadosBancarios.setNumeroConta(dto.dadosBancarios().getNumeroConta());
            novoBeneficiario.setDadosBancarios(dadosBancarios);
        }
        if(dto.valorAutorizado() != null){
            novoBeneficiario.setValorAutorizado(dto.valorAutorizado());
        }
        else{
            novoBeneficiario.setValorAutorizado(BigDecimal.valueOf(200));
        }

        if (dto.contato() != null) {
            novoBeneficiario.setContato(dto.contato());
        }

        LocalDate inicio = LocalDate.now();
        novoBeneficiario.setCriadoEm(inicio);
        novoBeneficiario.setAtualizadoEm(inicio);
        novoBeneficiario.setStatus(Status.ATIVO);

        beneficiarioRepository.save(novoBeneficiario);
        return processoWordGenerator.gerar(novoBeneficiario, inicio);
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
            if (!Objects.equals(beneficiario.getCpf(), dto.cpf())) {
                throw new IllegalArgumentException("CPF não pode ser alterado.");
            }
        }
        if (dto.endereco() != null) {
            Endereco endereco = new Endereco();
            endereco.setBairro(dto.endereco().getBairro());
            endereco.setLogradouro(dto.endereco().getLogradouro());
            endereco.setNumero(dto.endereco().getNumero() != null && !dto.endereco().getNumero().isBlank() ? dto.endereco().getNumero() : "S/N");
            beneficiario.setEndereco(endereco);
        }
        if(dto.dadosBancarios() != null){
            if (!Objects.equals(
                    beneficiario.getDadosBancarios(),
                    dto.dadosBancarios()
            )) {
                if(beneficiarioRepository.existsByDadosBancarios(dto.dadosBancarios())){
                    throw new IllegalArgumentException("Conta Bancaria já cadastrada.");
                }
                DadosBancarios dadosBancarios = new DadosBancarios();
                dadosBancarios.setAgencia(dto.dadosBancarios().getAgencia());
                dadosBancarios.setBanco(dto.dadosBancarios().getBanco());
                dadosBancarios.setNumeroConta(dto.dadosBancarios().getNumeroConta());
                beneficiario.setDadosBancarios(dadosBancarios);
            }

        }

        if(dto.valorAutorizado() != null){
            beneficiario.setValorAutorizado(dto.valorAutorizado());
        }

        if (dto.contato() != null) {
            beneficiario.setContato(dto.contato());
        }

        beneficiario.setAtualizadoEm(LocalDate.now());

    }

    @Transactional
    public void atualizarStatusBeneficiario(Long id, BeneficiarioUpdateStatusDTO dto){
        Beneficiario beneficiario = beneficiarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiario não encontrado."));
        if(!beneficiario.getStatus().equals(dto.status())){
            beneficiario.setStatus(dto.status());
            beneficiario.setAtualizadoEm(LocalDate.now());
        }
    }

    @Transactional
    public void deletarBeneficiario(Long id) {

        if (!beneficiarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Beneficiario não encontrado.");
        }

        reciboRepository.excluirPorBeneficiario(id);
        beneficiarioRepository.deleteById(id);
    }

}
