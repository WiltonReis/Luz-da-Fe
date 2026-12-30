package br.com.fatcatstudio.luzdafe.identity.domain;

import java.util.Objects;

/**
 * Who the provider says the person is. The account key is {@code (provider, subject)}, never the
 * e-mail, which can change hands.
 */
public record ExternalIdentity(IdentityProvider provider, String subject, String email, String displayName) {

    public ExternalIdentity {
        Objects.requireNonNull(provider, "provider");
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("subject must not be blank");
        }
        Objects.requireNonNull(email, "email");
    }

    /** Never prints personal data in logs. */
    @Override
    public String toString() {
        return "ExternalIdentity[provider=" + provider + "]";
    }
}
