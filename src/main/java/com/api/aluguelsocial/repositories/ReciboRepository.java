package com.api.aluguelsocial.repositories;

import com.api.aluguelsocial.models.entities.Recibo;
import com.api.aluguelsocial.models.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReciboRepository extends JpaRepository<Recibo, UUID> {

    // Consultas paginadas
    Page<Recibo> findAllByReferencia(YearMonth referencia, Pageable pageable);

    Page<Recibo> findByBeneficiarioNomeCompleto(String nomeCompleto, Pageable pageable);

    Page<Recibo> findByBeneficiarioCpf(String cpf, Pageable pageable);

    // Consultas por beneficiário
    List<Recibo> findAllByBeneficiarioId(Long beneficiarioId);

    @Query("SELECT r FROM Recibo r JOIN FETCH r.beneficiario WHERE r.referencia = :referencia")
    List<Recibo> buscarParaDocumentos(@Param("referencia") YearMonth referencia);

    Optional<Recibo> findByReferenciaAndBeneficiarioId(YearMonth referencia, Long beneficiarioId);

    // Verificação de duplicidade
    boolean existsByReferenciaAndBeneficiarioId(
            YearMonth referencia,
            Long beneficiarioId
    );

    // Exclusões em lote
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Recibo r WHERE r.referencia = :referencia")
    void excluirPorReferencia(@Param("referencia") YearMonth referencia);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Recibo r WHERE r.beneficiario.id = :beneficiarioId")
    void excluirPorBeneficiario(@Param("beneficiarioId") Long beneficiarioId);

    boolean existsByReferencia(YearMonth referencia);

    Long countByReferencia(YearMonth referencia);

    @Query("""
    SELECT SUM(r.valor)
    FROM Recibo r
    WHERE r.referencia = :referencia
""")
    Optional<BigDecimal> somarValorRecibos(
            @Param("referencia") YearMonth referencia
    );
}
