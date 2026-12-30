package com.api.aluguelsocial.repositories;

import com.api.aluguelsocial.models.entities.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RefreshToken r WHERE r.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RefreshToken r SET r.revogado = true WHERE r.usuario.id = :usuarioId AND r.revogado = false")
    int revogarTodosDoUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE RefreshToken r SET r.revogado = true WHERE r.familiaId = :familiaId AND r.revogado = false")
    int revogarFamilia(@Param("familiaId") UUID familiaId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM RefreshToken r WHERE r.usuario.id = :usuarioId")
    int excluirDoUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM RefreshToken r WHERE r.expiraEm < :instante")
    int excluirExpirados(@Param("instante") Instant instante);
}