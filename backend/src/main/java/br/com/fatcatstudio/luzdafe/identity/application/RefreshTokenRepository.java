package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {

    Optional<UUID> findOwner(String tokenHash);

    Optional<RefreshToken> findByHash(String tokenHash);

    UUID add(UUID userId, UUID familyId, String tokenHash, Instant createdAt, Instant expiresAt);

    void markReplaced(UUID id, UUID replacedBy, Instant now);

    void revokeFamily(UUID familyId, Instant now);

    void deleteExpired(Instant now);
}
