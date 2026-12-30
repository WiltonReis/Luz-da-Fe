package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.application.Account;
import br.com.fatcatstudio.luzdafe.identity.application.UserRepository;
import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.User;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
class JpaUserRepository implements UserRepository {

    private final UserJpaRepository users;
    private final ExternalIdentityJpaRepository identities;
    private final JdbcClient jdbc;

    @Override
    public User findOrCreate(ExternalIdentity identity, Instant now) {
        lockSignIn(identity);
        var existing = identities.findByProviderAndSubject(identity.provider(), identity.subject());
        if (existing.isPresent()) {
            existing.get().updateEmail(identity.email());
            return existing.get().getUser().toDomain();
        }
        var user = users.save(new UserEntity(identity.displayName(), now));
        identities.saveAndFlush(new ExternalIdentityEntity(user, identity, now));
        return user.toDomain();
    }

    /** Two first sign-ins of the same person at once wait for each other instead of breaking the unique key. */
    private void lockSignIn(ExternalIdentity identity) {
        jdbc.sql("select pg_advisory_xact_lock(hashtextextended(:key, 0))")
                .param("key", identity.provider() + ":" + identity.subject())
                .query((_, _) -> true)
                .single();
    }

    @Override
    public Optional<User> lockById(UUID id) {
        return users.lockById(id).map(UserEntity::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findAccount(UUID id) {
        return identities.findAccount(id);
    }

    @Override
    public void delete(UUID id) {
        // Identities, roles and refresh tokens go together (ON DELETE CASCADE).
        users.lockById(id).ifPresent(users::delete);
    }
}
