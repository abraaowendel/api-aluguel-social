package com.api.aluguelsocial.repositories;

import com.api.aluguelsocial.models.dto.ReciboDTO;
import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.Recibo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ReciboRepository extends JpaRepository<Recibo, UUID> {

    Page<Recibo> findByReferencia(LocalDate referencia, Pageable pageable);

    Page<Recibo> findByNomeCompleto(String nomeCompleto, Pageable pageable);

    Page<Recibo> findByCpf(String cpf, Pageable pageable);

    Optional<Recibo> findAllByBeneficiario(Beneficiario beneficiario);
}
