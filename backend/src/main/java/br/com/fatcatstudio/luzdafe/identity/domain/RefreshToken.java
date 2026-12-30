package br.com.fatcatstudio.luzdafe.identity.domain;

import java.time.Instant;
import java.util.UUID;

/** A stored refresh token. All tokens born from the same sign-in share {@code familyId}. */
public record RefreshToken(UUID id, UUID userId, UUID familyId, Instant expiresAt, Instant revokedAt) {

    /** Already used or signed out: showing it again means it may have been copied. */
    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpiredAt(Instant now) {
        return !now.isBefore(expiresAt);
    }
}
