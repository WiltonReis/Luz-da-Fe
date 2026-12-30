package br.com.fatcatstudio.luzdafe.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.fatcatstudio.luzdafe.support.FakeGoogle;
import br.com.fatcatstudio.luzdafe.support.IntegrationTest;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class GoogleSignInTest extends IntegrationTest {

    @Test
    void firstSignInCreatesTheAccountAndOpensASession() {
        var subject = newSubject();

        var response = signIn(subject);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().path("expiresIn").asInt()).isEqualTo(900);
        assertThat(response.body().path("user").path("displayName").asString()).isEqualTo("Ana Souza");
        assertThat(response.raw().headers().firstValue("Cache-Control").orElse("")).contains("no-store");
        var me = get("/api/v1/users/me", response.text("accessToken"));
        assertThat(me.status()).isEqualTo(200);
        assertThat(me.text("id")).isEqualTo(response.body().path("user").path("id").asString());
        assertThat(me.text("email")).isEqualTo(subject + "@example.com");
    }

    @Test
    void theAccountFollowsTheSubjectEvenWhenTheEmailChanges() {
        var subject = newSubject();
        var first = signIn(subject);
        var claims = FakeGoogle.claims(subject, nonce(), clock.instant()).claim("email", "new-" + subject + "@example.com");

        var second = postIdToken(FakeGoogle.sign(claims.build(), FakeGoogle.KEY));

        assertThat(second.body().path("user").path("id")).isEqualTo(first.body().path("user").path("id"));
        assertThat(get("/api/v1/users/me", second.text("accessToken")).text("email")).startsWith("new-");
    }

    @Test
    void anotherSubjectWithTheSameEmailIsAnotherAccount() {
        var victim = newSubject();
        var victimSession = signIn(victim);
        var claims = FakeGoogle.claims(newSubject(), nonce(), clock.instant()).claim("email", victim + "@example.com");

        var other = postIdToken(FakeGoogle.sign(claims.build(), FakeGoogle.KEY));

        assertThat(other.status()).isEqualTo(200);
        assertThat(other.body().path("user").path("id")).isNotEqualTo(victimSession.body().path("user").path("id"));
    }

    @Test
    void acceptsATokenWithoutName() {
        var claims = FakeGoogle.claims(newSubject(), nonce(), clock.instant()).claim("name", null);

        var response = postIdToken(FakeGoogle.sign(claims.build(), FakeGoogle.KEY));

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().path("user").path("displayName").isNull()).isTrue();
    }

    @Test
    void acceptsAVeryLongName() {
        var claims = FakeGoogle.claims(newSubject(), nonce(), clock.instant()).claim("name", "a".repeat(500));

        assertThat(postIdToken(FakeGoogle.sign(claims.build(), FakeGoogle.KEY)).status()).isEqualTo(200);
    }

    static Stream<Arguments> tamperedClaims() {
        return Stream.of(
                tampered("audience of another app", c -> c.audience("other-app.apps.googleusercontent.com")),
                tampered("no audience", c -> c.audience((String) null)),
                tampered("other issuer", c -> c.issuer("https://accounts.google.com.evil.com")),
                tampered("no issuer", c -> c.issuer(null)),
                tampered("no expiry", c -> c.expirationTime(null)),
                tampered("expired", c -> c.expirationTime(new Date(System.currentTimeMillis() - 3_600_000))),
                tampered("no subject", c -> c.subject(null)),
                tampered("blank subject", c -> c.subject(" ")),
                tampered("unverified e-mail", c -> c.claim("email_verified", false)),
                tampered("no e-mail verification", c -> c.claim("email_verified", null)),
                tampered("no e-mail", c -> c.claim("email", null)));
    }

    private static Arguments tampered(String name, UnaryOperator<JWTClaimsSet.Builder> change) {
        return Arguments.argumentSet(name, change);
    }

    @ParameterizedTest
    @MethodSource("tamperedClaims")
    void rejectsTokensThatAreNotForUs(UnaryOperator<JWTClaimsSet.Builder> change) {
        var subject = newSubject();
        var claims = change.apply(FakeGoogle.claims(subject, nonce(), clock.instant()));

        assertRejected(postIdToken(FakeGoogle.sign(claims.build(), FakeGoogle.KEY)), "INVALID_GOOGLE_TOKEN");
        assertThat(usersWithSubject(subject)).isZero();
    }

    @Test
    void rejectsForgedSignatures() throws Exception {
        var claims = FakeGoogle.claims(newSubject(), nonce(), clock.instant()).build();
        var impostorWithSameKeyId = FakeGoogle.newKey(FakeGoogle.KEY.getKeyID());
        var hmacWithPublicKey = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        hmacWithPublicKey.sign(new MACSigner(FakeGoogle.KEY.toRSAPublicKey().getEncoded()));

        for (var token : List.of(
                FakeGoogle.sign(claims, impostorWithSameKeyId),
                FakeGoogle.sign(claims, FakeGoogle.newKey("unknown")),
                new PlainJWT(claims).serialize(),
                hmacWithPublicKey.serialize(),
                "not-a-jwt")) {
            assertRejected(postIdToken(token), "INVALID_GOOGLE_TOKEN");
        }
    }

    @Test
    void rejectsAReplayedToken() {
        var token = FakeGoogle.sign(FakeGoogle.claims(newSubject(), nonce(), clock.instant()).build(), FakeGoogle.KEY);
        assertThat(postIdToken(token).status()).isEqualTo(200);

        assertRejected(postIdToken(token), "INVALID_NONCE");
    }

    @Test
    void rejectsUnknownMissingAndExpiredNonces() {
        var expired = nonce();
        clock.advance(Duration.ofMinutes(10));

        for (var nonce : new String[] {"made-up", null, expired}) {
            var claims = FakeGoogle.claims(newSubject(), nonce, clock.instant()).build();
            assertRejected(postIdToken(FakeGoogle.sign(claims, FakeGoogle.KEY)), "INVALID_NONCE");
        }
    }

    @Test
    void replayInParallelOpensASingleSession() throws Exception {
        var token = FakeGoogle.sign(FakeGoogle.claims(newSubject(), nonce(), clock.instant()).build(), FakeGoogle.KEY);

        assertThat(inParallel(8, () -> postIdToken(token).status())).containsOnlyOnce(200);
    }

    @Test
    void firstSignInFromTwoDevicesAtOnceCreatesOneUser() throws Exception {
        var subject = newSubject();

        assertThat(inParallel(8, () -> signIn(subject).status())).containsOnly(200);
        assertThat(usersWithSubject(subject)).isEqualTo(1);
    }

    @Test
    void blockedAccountCannotSignIn() {
        var subject = newSubject();
        var id = signIn(subject).body().path("user").path("id").asString();
        jdbc.sql("update users set status = 'BLOCKED' where id = :id::uuid").param("id", id).update();

        var response = signIn(subject);

        assertThat(response.status()).isEqualTo(403);
        assertThat(response.text("code")).isEqualTo("ACCOUNT_BLOCKED");
    }

    @Test
    void validatesTheRequestWithoutEchoingIt() {
        var missing = postRaw("/api/v1/auth/google", "{}");
        assertThat(missing.status()).isEqualTo(400);
        assertThat(missing.text("code")).isEqualTo("VALIDATION_FAILED");

        var tooLong = postIdToken("secret".repeat(1000));
        assertThat(tooLong.status()).isEqualTo(400);
        assertThat(tooLong.raw().body()).doesNotContain("secret");

        assertThat(postRaw("/api/v1/auth/google", "{broken").status()).isEqualTo(400);
        assertThat(postIdToken("x".repeat(20_000)).status()).isEqualTo(413);
    }

    private void assertRejected(Response response, String code) {
        assertThat(response.status()).isEqualTo(401);
        assertThat(response.text("code")).isEqualTo(code);
        assertThat(response.body().has("accessToken")).isFalse();
    }

    private long usersWithSubject(String subject) {
        return jdbc.sql("select count(*) from external_identities where subject = :s").param("s", subject)
                .query(Long.class).single();
    }

    static <T> List<T> inParallel(int times, Callable<T> task) throws Exception {
        try (var executor = Executors.newFixedThreadPool(times)) {
            var futures = executor.invokeAll(java.util.Collections.nCopies(times, task));
            var results = new java.util.ArrayList<T>();
            for (var future : futures) {
                results.add(future.get());
            }
            return results;
        }
    }
}
