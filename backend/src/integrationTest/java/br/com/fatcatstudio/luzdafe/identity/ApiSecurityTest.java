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
import java.io.ByteArrayInputStream;
import java.net.http.HttpRequest;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApiSecurityTest extends IntegrationTest {

    @Test
    void privateEndpointsRequireAToken() {
        for (var path : List.of("/api/v1/users/me", "/api/v1/anything", "/api/v1/admin/daily-words", "/", "/actuator/env")) {
            var response = get(path, null);
            assertThat(response.status()).as(path).isEqualTo(401);
            assertThat(response.text("code")).isEqualTo("UNAUTHENTICATED");
        }
        assertThat(delete("/api/v1/users/me", null).status()).isEqualTo(401);
    }

    @Test
    void healthIsPublicWithoutDetails() {
        var response = get("/actuator/health", null);

        assertThat(response.status()).isEqualTo(200);
        assertThat(response.body().has("components")).isFalse();
    }

    @Test
    void userIsNotAdminAndCannotLeaveTheApi() {
        var token = signIn(newSubject()).text("accessToken");

        assertThat(get("/api/v1/admin/daily-words", token).status()).isEqualTo(403);
        assertThat(get("/actuator/env", token).status()).isEqualTo(403);
    }

    @Test
    void refusesTokensWeDidNotIssueForThisApi() throws Exception {
        var id = signIn(newSubject()).body().path("user").path("id").asString();
        var valid = ownClaims(id).build();
        assertThat(get("/api/v1/users/me", FakeGoogle.sign(valid, SIGNING_KEY)).status()).isEqualTo(200);

        var hmacWithPublicKey = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), valid);
        hmacWithPublicKey.sign(new MACSigner(SIGNING_KEY.toRSAPublicKey().getEncoded()));
        for (var token : List.of(
                FakeGoogle.sign(valid, FakeGoogle.newKey("other")),
                new PlainJWT(valid).serialize(),
                hmacWithPublicKey.serialize(),
                FakeGoogle.sign(ownClaims(id).audience("other").build(), SIGNING_KEY),
                FakeGoogle.sign(ownClaims(id).issuer("https://other").build(), SIGNING_KEY),
                FakeGoogle.sign(ownClaims(id)
                        .issueTime(Date.from(clock.instant().minusSeconds(61)))
                        .expirationTime(Date.from(clock.instant().minusSeconds(1))).build(), SIGNING_KEY))) {
            assertThat(get("/api/v1/users/me", token).status()).isEqualTo(401);
        }
    }

    @Test
    void aGoogleTokenDoesNotOpenTheApi() {
        var token = FakeGoogle.sign(FakeGoogle.claims(newSubject(), nonce(), clock.instant()).build(), FakeGoogle.KEY);

        assertThat(get("/api/v1/users/me", token).status()).isEqualTo(401);
    }

    @Test
    void aRefreshTokenDoesNotOpenTheApi() {
        assertThat(get("/api/v1/users/me", signIn(newSubject()).text("refreshToken")).status()).isEqualTo(401);
    }

    @Test
    void refusesBodiesWithoutDeclaredSize() {
        var chunked = request("/api/v1/auth/refresh", null)
                .version(java.net.http.HttpClient.Version.HTTP_1_1)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofInputStream(() -> new ByteArrayInputStream("{}".getBytes())));

        assertThat(send(chunked).status()).isEqualTo(411);
    }

    private JWTClaimsSet.Builder ownClaims(String subject) {
        return new JWTClaimsSet.Builder().subject(subject).issuer("https://api.test").audience("luzdafe-api")
                .issueTime(Date.from(clock.instant()))
                .expirationTime(Date.from(clock.instant().plusSeconds(60)))
                .claim("roles", List.of("USER"));
    }
}
