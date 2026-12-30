package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.application.RefreshTokenRepository;
import br.com.fatcatstudio.luzdafe.identity.domain.RefreshToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
class JpaRefreshTokenRepository implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository tokens;

    @Override
    public Optional<UUID> findOwner(String tokenHash) {
        return tokens.findOwner(tokenHash);
    }

    @Override
    public Optional<RefreshToken> findByHash(String tokenHash) {
        return tokens.findByTokenHash(tokenHash).map(RefreshTokenEntity::toDomain);
    }

    @Override
    public UUID add(UUID userId, UUID familyId, String tokenHash, Instant createdAt, Instant expiresAt) {
        return tokens.saveAndFlush(new RefreshTokenEntity(userId, familyId, tokenHash, createdAt, expiresAt)).getId();
    }

    @Override
    public void markReplaced(UUID id, UUID replacedBy, Instant now) {
        tokens.markReplaced(id, replacedBy, now);
    }

    @Override
    public void revokeFamily(UUID familyId, Instant now) {
        tokens.revokeFamily(familyId, now);
    }

    @Override
    public void deleteExpired(Instant now) {
        tokens.deleteExpired(now);
    }
}
