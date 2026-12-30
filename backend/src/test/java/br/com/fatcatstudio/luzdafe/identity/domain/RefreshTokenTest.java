package br.com.fatcatstudio.luzdafe.identity.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {

    private static final Instant EXPIRY = Instant.parse("2026-12-29T12:00:00Z");
    private final RefreshToken token = new RefreshToken(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), EXPIRY, null);

    @Test
    void isValidUntilJustBeforeTheExpiry() {
        assertThat(token.isExpiredAt(EXPIRY.minusMillis(1))).isFalse();
    }

    @Test
    void isExpiredExactlyAtTheExpiry() {
        assertThat(token.isExpiredAt(EXPIRY)).isTrue();
    }
}
