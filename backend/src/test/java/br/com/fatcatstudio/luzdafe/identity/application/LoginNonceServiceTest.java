package br.com.fatcatstudio.luzdafe.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class LoginNonceServiceTest {

    private final IdentityFixture fixture = new IdentityFixture();

    @Test
    void acceptsAnIssuedNonceOnlyOnce() {
        var nonce = fixture.nonces.issue();

        assertThat(fixture.nonces.consume(nonce)).isTrue();
        assertThat(fixture.nonces.consume(nonce)).isFalse();
    }

    @Test
    void rejectsAnExpiredNonce() {
        var nonce = fixture.nonces.issue();
        fixture.clock.advance(Duration.ofMinutes(10));

        assertThat(fixture.nonces.consume(nonce)).isFalse();
    }

    @Test
    void rejectsMissingOrUnknownNonce() {
        assertThat(fixture.nonces.consume(null)).isFalse();
        assertThat(fixture.nonces.consume("made-up")).isFalse();
    }

    @Test
    void storesOnlyTheHash() {
        var nonce = fixture.nonces.issue();

        assertThat(fixture.nonceStore.expiryByHash).hasSize(1).doesNotContainKey(nonce);
    }
}
