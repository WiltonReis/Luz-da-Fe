package br.com.fatcatstudio.luzdafe.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.SignedJWT;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class SessionServiceTest {

    private final IdentityFixture fixture = new IdentityFixture();

    @Test
    void theSamePersonAlwaysGetsTheSameUser() {
        assertThat(open().user().id()).isEqualTo(open().user().id());
    }

    @Test
    void accessTokenIsSignedShortLivedAndCarriesNoPersonalData() throws Exception {
        var session = open();

        var jwt = SignedJWT.parse(session.accessToken());
        assertThat(jwt.verify(new RSASSAVerifier(IdentityFixture.KEY.toRSAPublicKey()))).isTrue();
        var claims = jwt.getJWTClaimsSet();
        assertThat(claims.getSubject()).isEqualTo(session.user().id().toString());
        assertThat(claims.getIssuer()).isEqualTo("https://issuer.test");
        assertThat(claims.getAudience()).containsExactly("luzdafe-api");
        assertThat(claims.getExpirationTime().toInstant()).isEqualTo(Instant.parse("2026-12-29T12:15:00Z"));
        assertThat(claims.getStringListClaim("roles")).isEqualTo(List.of("USER"));
        assertThat(claims.getClaims().keySet()).containsExactlyInAnyOrder("iss", "aud", "sub", "iat", "exp", "roles");
    }

    @Test
    void storesOnlyTheHashOfTheRefreshToken() {
        assertThat(fixture.refreshTokens.byHash).doesNotContainKey(open().refreshToken());
    }

    @Test
    void refreshSwapsTheRefreshToken() {
        var first = open();

        var second = fixture.sessions.refresh(first.refreshToken()).orElseThrow();

        assertThat(second.refreshToken()).isNotEqualTo(first.refreshToken());
        assertThat(second.user()).isEqualTo(first.user());
        assertThat(fixture.sessions.refresh(second.refreshToken())).isPresent();
    }

    @Test
    void reusingASwappedTokenKillsTheWholeSession() {
        var stolen = open().refreshToken();
        var current = fixture.sessions.refresh(stolen).orElseThrow().refreshToken();

        assertThat(fixture.sessions.refresh(stolen)).isEmpty();
        assertThat(fixture.sessions.refresh(current)).isEmpty();
    }

    @Test
    void reuseDoesNotAffectOtherDevices() {
        var otherDevice = open().refreshToken();
        var stolen = open().refreshToken();
        fixture.sessions.refresh(stolen);
        fixture.sessions.refresh(stolen);

        assertThat(fixture.sessions.refresh(otherDevice)).isPresent();
    }

    @Test
    void rejectsExpiredAndUnknownRefreshTokens() {
        var token = open().refreshToken();
        fixture.clock.advance(Duration.ofDays(60));

        assertThat(fixture.sessions.refresh(token)).isEmpty();
        assertThat(fixture.sessions.refresh("made-up")).isEmpty();
    }

    @Test
    void blockedUserCannotRefresh() {
        var session = open();
        fixture.users.block(session.user().id());

        assertThat(fixture.sessions.refresh(session.refreshToken())).isEmpty();
    }

    @Test
    void closingEndsTheSession() {
        var token = open().refreshToken();

        fixture.sessions.close(token);

        assertThat(fixture.sessions.refresh(token)).isEmpty();
    }

    @Test
    void closingWithAnOldTokenAlsoEndsTheCurrentOne() {
        var old = open().refreshToken();
        var current = fixture.sessions.refresh(old).orElseThrow().refreshToken();

        fixture.sessions.close(old);

        assertThat(fixture.sessions.refresh(current)).isEmpty();
    }

    @Test
    void closingAnUnknownTokenDoesNothing() {
        var token = open().refreshToken();

        fixture.sessions.close("made-up");

        assertThat(fixture.sessions.refresh(token)).isPresent();
    }

    private Session open() {
        return fixture.sessions.open(IdentityFixture.ANA).orElseThrow();
    }
}
