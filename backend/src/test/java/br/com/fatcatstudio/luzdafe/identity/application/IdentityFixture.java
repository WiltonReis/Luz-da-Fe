package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.IdentityProvider;
import br.com.fatcatstudio.luzdafe.identity.domain.RefreshToken;
import br.com.fatcatstudio.luzdafe.identity.domain.Role;
import br.com.fatcatstudio.luzdafe.identity.domain.User;
import br.com.fatcatstudio.luzdafe.identity.domain.UserStatus;
import br.com.fatcatstudio.luzdafe.shared.security.JwtProperties;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/** The identity services wired with in-memory ports and a clock the test controls. */
class IdentityFixture {

    static final RSAKey KEY = generateKey();
    static final ExternalIdentity ANA = new ExternalIdentity(IdentityProvider.GOOGLE, "sub-ana", "ana@example.com", "Ana");

    final MutableClock clock = new MutableClock(Instant.parse("2026-12-29T12:00:00Z"));
    final FakeUsers users = new FakeUsers();
    final FakeRefreshTokens refreshTokens = new FakeRefreshTokens();
    final FakeNonces nonceStore = new FakeNonces();
    final FakeVerifier verifier = new FakeVerifier();

    final AuthProperties properties = new AuthProperties(Duration.ofDays(60), Duration.ofMinutes(10),
            new AuthProperties.Google("web-client", URI.create("https://example.com/certs")));
    final JwtProperties jwtProperties =
            new JwtProperties(new ByteArrayResource(new byte[0]), "https://issuer.test", "luzdafe-api", Duration.ofMinutes(15));

    final AccessTokenIssuer accessTokens =
            new AccessTokenIssuer(new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(KEY))), jwtProperties, clock);
    final LoginNonceService nonces = new LoginNonceService(nonceStore, properties, clock);
    final SessionService sessions = new SessionService(users, refreshTokens, accessTokens, properties, clock);
    final SignInService signIn = new SignInService(verifier, nonces, sessions);

    private static RSAKey generateKey() {
        try {
            return new RSAKeyGenerator(2048).keyID("test").generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    static class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }
    }

    static class FakeVerifier implements ExternalIdentityVerifier {
        Result result = new Result.Invalid();

        @Override
        public Result verify(String idToken) {
            return result;
        }
    }

    static class FakeUsers implements UserRepository {
        final Map<UUID, User> byId = new HashMap<>();
        final Map<String, UUID> bySubject = new HashMap<>();

        void block(UUID id) {
            byId.computeIfPresent(id, (_, u) -> new User(u.id(), u.displayName(), UserStatus.BLOCKED, u.roles()));
        }

        @Override
        public User findOrCreate(ExternalIdentity identity, Instant now) {
            var id = bySubject.computeIfAbsent(identity.subject(), _ -> UUID.randomUUID());
            return byId.computeIfAbsent(id, _ -> new User(id, identity.displayName(), UserStatus.ACTIVE, Set.of(Role.USER)));
        }

        @Override
        public Optional<User> lockById(UUID id) {
            return Optional.ofNullable(byId.get(id));
        }

        @Override
        public Optional<Account> findAccount(UUID id) {
            return lockById(id).map(u -> new Account(u.id(), u.displayName(), "", u.status()));
        }

        @Override
        public void delete(UUID id) {
            byId.remove(id);
        }
    }

    static class FakeRefreshTokens implements RefreshTokenRepository {
        final Map<String, RefreshToken> byHash = new LinkedHashMap<>();

        @Override
        public Optional<UUID> findOwner(String tokenHash) {
            return findByHash(tokenHash).map(RefreshToken::userId);
        }

        @Override
        public Optional<RefreshToken> findByHash(String tokenHash) {
            return Optional.ofNullable(byHash.get(tokenHash));
        }

        @Override
        public UUID add(UUID userId, UUID familyId, String tokenHash, Instant createdAt, Instant expiresAt) {
            var id = UUID.randomUUID();
            byHash.put(tokenHash, new RefreshToken(id, userId, familyId, expiresAt, null));
            return id;
        }

        @Override
        public void markReplaced(UUID id, UUID replacedBy, Instant now) {
            byHash.replaceAll((_, t) -> t.id().equals(id) ? revoked(t, now) : t);
        }

        @Override
        public void revokeFamily(UUID familyId, Instant now) {
            byHash.replaceAll((_, t) -> t.familyId().equals(familyId) && !t.isRevoked() ? revoked(t, now) : t);
        }

        @Override
        public void deleteExpired(Instant now) {
            byHash.values().removeIf(t -> !t.expiresAt().isAfter(now));
        }

        private static RefreshToken revoked(RefreshToken t, Instant now) {
            return new RefreshToken(t.id(), t.userId(), t.familyId(), t.expiresAt(), now);
        }
    }

    static class FakeNonces implements LoginNonceRepository {
        final Map<String, Instant> expiryByHash = new HashMap<>();

        @Override
        public void add(String nonceHash, Instant expiresAt) {
            expiryByHash.put(nonceHash, expiresAt);
        }

        @Override
        public boolean consume(String nonceHash, Instant now) {
            var expiry = expiryByHash.remove(nonceHash);
            return expiry != null && expiry.isAfter(now);
        }

        @Override
        public void deleteExpired(Instant now) {
            expiryByHash.values().removeIf(expiry -> !expiry.isAfter(now));
        }
    }
}
