package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.OpaqueToken;
import br.com.fatcatstudio.luzdafe.identity.domain.User;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Opens, renews and closes sessions. */
@Service
@RequiredArgsConstructor
public class SessionService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final AccessTokenIssuer accessTokens;
    private final AuthProperties properties;
    private final Clock clock;

    /** Empty when the account is blocked. */
    @Transactional
    public Optional<Session> open(ExternalIdentity identity) {
        var user = users.findOrCreate(identity, clock.instant());
        if (!user.isActive()) {
            return Optional.empty();
        }
        return Optional.of(issue(user, UUID.randomUUID()).session());
    }

    /** Empty when the refresh token is not usable. */
    @Transactional
    public Optional<Session> refresh(String refreshToken) {
        var now = clock.instant();
        var hash = new OpaqueToken(refreshToken).hash();
        // The user is locked before the token is read: a theft response and a concurrent refresh
        // of the same session run one after the other, never interleaved.
        var user = refreshTokens.findOwner(hash).flatMap(users::lockById).filter(User::isActive);
        var token = user.flatMap(_ -> refreshTokens.findByHash(hash));
        if (token.isEmpty() || token.get().isExpiredAt(now)) {
            return Optional.empty();
        }
        var current = token.get();
        if (current.isRevoked()) {
            // An already used token came back: it was copied. Returning (not throwing) keeps the revocation.
            refreshTokens.revokeFamily(current.familyId(), now);
            return Optional.empty();
        }
        var issued = issue(user.get(), current.familyId());
        refreshTokens.markReplaced(current.id(), issued.refreshTokenId(), now);
        return Optional.of(issued.session());
    }

    @Transactional
    public void close(String refreshToken) {
        var hash = new OpaqueToken(refreshToken).hash();
        refreshTokens.findOwner(hash)
                .flatMap(users::lockById)
                .flatMap(_ -> refreshTokens.findByHash(hash))
                .ifPresent(token -> refreshTokens.revokeFamily(token.familyId(), clock.instant()));
    }

    private Issued issue(User user, UUID familyId) {
        var now = clock.instant();
        var refreshToken = OpaqueToken.generate();
        var id = refreshTokens.add(user.id(), familyId, refreshToken.hash(), now, now.plus(properties.refreshTokenTtl()));
        return new Issued(id, new Session(accessTokens.issue(user), refreshToken.value(), accessTokens.timeToLive(), user));
    }

    private record Issued(UUID refreshTokenId, Session session) {}
}
