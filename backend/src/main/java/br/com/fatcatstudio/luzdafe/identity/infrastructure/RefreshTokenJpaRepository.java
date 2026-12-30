package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    @Query("select t.userId from RefreshTokenEntity t where t.tokenHash = :tokenHash")
    Optional<UUID> findOwner(String tokenHash);

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshTokenEntity t set t.replacedBy = :replacedBy, t.revokedAt = :now where t.id = :id")
    void markReplaced(UUID id, UUID replacedBy, Instant now);

    @Modifying
    @Query("update RefreshTokenEntity t set t.revokedAt = :now where t.familyId = :familyId and t.revokedAt is null")
    void revokeFamily(UUID familyId, Instant now);

    @Modifying
    @Query("delete from RefreshTokenEntity t where t.expiresAt <= :now")
    void deleteExpired(Instant now);
}
