package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.User;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    /** Finds the user by {@code (provider, subject)} or creates it; safe under concurrent first sign-ins. */
    User findOrCreate(ExternalIdentity identity, Instant now);

    /** Serializes session changes of one user until the transaction ends. */
    Optional<User> lockById(UUID id);

    Optional<Account> findAccount(UUID id);

    /** Removes the user and everything linked to it. */
    void delete(UUID id);
}
