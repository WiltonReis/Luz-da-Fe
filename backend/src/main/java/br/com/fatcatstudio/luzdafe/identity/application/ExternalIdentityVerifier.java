package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;

/** Port: proves an identity with an external provider (Google today, Apple with iOS). */
public interface ExternalIdentityVerifier {

    Result verify(String idToken);

    sealed interface Result {
        /** The token is authentic; {@code nonce} still has to be consumed by the caller. */
        record Verified(ExternalIdentity identity, String nonce) implements Result {}

        record Invalid() implements Result {}

        /** The provider's keys could not be fetched: nothing can be said about the token. */
        record Unavailable() implements Result {}
    }
}
