package br.com.fatcatstudio.luzdafe.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.fatcatstudio.luzdafe.identity.application.ExpiredCredentialsCleanup;
import br.com.fatcatstudio.luzdafe.support.IntegrationTest;
import java.time.Duration;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SessionTest extends IntegrationTest {

    @Autowired
    private ExpiredCredentialsCleanup cleanup;

    @Test
    void refreshRotatesBothTokens() {
        var first = signIn(newSubject());
        clock.advance(Duration.ofMinutes(15).plusSeconds(1));
        assertThat(get("/api/v1/users/me", first.text("accessToken")).status()).isEqualTo(401);

        var second = refresh(first.text("refreshToken"));

        assertThat(second.status()).isEqualTo(200);
        assertThat(second.text("refreshToken")).isNotEqualTo(first.text("refreshToken"));
        assertThat(get("/api/v1/users/me", second.text("accessToken")).status()).isEqualTo(200);
    }

    @Test
    void reusedRefreshTokenEndsTheWholeSessionForGood() {
        var stolen = signIn(newSubject()).text("refreshToken");
        var current = refresh(stolen).text("refreshToken");

        assertInvalid(refresh(stolen));
        assertInvalid(refresh(current));
    }

    @Test
    void parallelRefreshNeverLeavesTwoLiveSessions() throws Exception {
        var token = signIn(newSubject()).text("refreshToken");

        var responses = GoogleSignInTest.inParallel(8, () -> refresh(token));

        assertThat(responses.stream().filter(r -> r.status() == 200)).hasSize(1);
        // The others were reuse: even the one that won is no longer valid.
        assertInvalid(refresh(responses.stream().filter(r -> r.status() == 200).findFirst().orElseThrow().text("refreshToken")));
    }

    @Test
    void theftDetectedDuringARotationKillsTheNewTokenToo() throws Exception {
        for (int i = 0; i < 20; i++) {
            var stolen = signIn(newSubject()).text("refreshToken");
            var current = refresh(stolen).text("refreshToken");
            try (var executor = Executors.newFixedThreadPool(2)) {
                var rotation = executor.submit(() -> refresh(current));
                var theft = executor.submit(() -> refresh(stolen));
                assertInvalid(theft.get());
                var rotated = rotation.get();
                if (rotated.status() == 200) {
                    assertInvalid(refresh(rotated.text("refreshToken")));
                }
            }
        }
    }

    @Test
    void refreshTokenExpires() {
        var token = signIn(newSubject()).text("refreshToken");
        clock.advance(Duration.ofDays(60));

        assertInvalid(refresh(token));
    }

    @Test
    void logoutEndsOnlyThatSession() {
        var subject = newSubject();
        var phone = signIn(subject).text("refreshToken");
        var tablet = signIn(subject).text("refreshToken");

        assertThat(logout(phone).status()).isEqualTo(204);

        assertInvalid(refresh(phone));
        assertThat(refresh(tablet).status()).isEqualTo(200);
        assertThat(logout("made-up").status()).isEqualTo(204);
    }

    @Test
    void databaseHoldsNoUsableToken() {
        var session = signIn(newSubject());

        var count = jdbc.sql("select count(*) from refresh_tokens where token_hash = :t")
                .param("t", session.text("refreshToken")).query(Long.class).single();

        assertThat(count).isZero();
    }

    @Test
    void cleanupRemovesOnlyWhatExpired() {
        signIn(newSubject());
        nonce();
        clock.advance(Duration.ofDays(60));
        var alive = signIn(newSubject()).text("refreshToken");
        nonce();

        cleanup.run();

        assertThat(expired("refresh_tokens")).isZero();
        assertThat(expired("login_nonces")).isZero();
        assertThat(refresh(alive).status()).isEqualTo(200);
    }

    private long expired(String table) {
        return jdbc.sql("select count(*) from " + table + " where expires_at <= :now")
                .param("now", java.sql.Timestamp.from(clock.instant())).query(Long.class).single();
    }

    private static void assertInvalid(Response response) {
        assertThat(response.status()).isEqualTo(401);
        assertThat(response.text("code")).isEqualTo("INVALID_REFRESH_TOKEN");
    }
}
