package com.api.aluguelsocial.repositories;

import com.api.aluguelsocial.models.entities.Beneficiario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

    Page<Beneficiario> findByNomeCompletoContainingIgnoreCase(String nomeCompleto, Pageable pageable);

    Page<Beneficiario> findByCpf(String cpf, Pageable pageable);

    boolean existsByCpf(String cpf);
}
