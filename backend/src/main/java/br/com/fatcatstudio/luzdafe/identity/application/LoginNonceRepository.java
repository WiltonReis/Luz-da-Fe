package br.com.fatcatstudio.luzdafe.identity.application;

import java.time.Instant;

public interface LoginNonceRepository {

    void add(String nonceHash, Instant expiresAt);

    /** Atomically marks the nonce as used. {@code false} when unknown, expired or already used. */
    boolean consume(String nonceHash, Instant now);

    void deleteExpired(Instant now);
}
