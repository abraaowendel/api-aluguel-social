package com.api.aluguelsocial.repositories;

import com.api.aluguelsocial.models.entities.Beneficiario;
import com.api.aluguelsocial.models.entities.DadosBancarios;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

    Page<Beneficiario> findByNomeCompletoContainingIgnoreCase(String nomeCompleto, Pageable pageable);

    Page<Beneficiario> findByCpf(String cpf, Pageable pageable);

    boolean existsByCpf(String cpf);

    boolean existsByDadosBancarios(@Valid @NotNull(message = "Campo Dados Bancarios não poder ser nulo.") DadosBancarios dadosBancarios);
    @Query("SELECT SUM(b.valorAutorizado) FROM Beneficiario b")
    Optional<BigDecimal> somarValorAutorizado();
}
