package br.com.fatcatstudio.luzdafe.support;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.RSAKey;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Whole application over real HTTP, with PostgreSQL in a container and a fake Google. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(IntegrationTest.Config.class)
public abstract class IntegrationTest {

    protected static final FakeGoogle GOOGLE = new FakeGoogle();
    protected static final RSAKey SIGNING_KEY = FakeGoogle.newKey("backend-key");
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final JsonMapper JSON = new JsonMapper();

    @Autowired
    protected JdbcClient jdbc;

    @Autowired
    protected MutableClock clock;

    @LocalServerPort
    private int port;

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {

        @Bean
        @ServiceConnection
        PostgreSQLContainer postgres() {
            return new PostgreSQLContainer("postgres:18");
        }

        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock();
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws JOSEException {
        var pem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getMimeEncoder().encodeToString(SIGNING_KEY.toRSAPrivateKey().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";
        registry.add("app.jwt.signing-key", () -> "base64:" + Base64.getEncoder().encodeToString(pem.getBytes()));
        registry.add("app.jwt.issuer", () -> "https://api.test");
        registry.add("app.auth.google.client-id", () -> FakeGoogle.CLIENT_ID);
        registry.add("app.auth.google.jwk-set-uri", GOOGLE::certsUri);
    }

    @BeforeEach
    void resetSharedState() {
        clock.reset();
        GOOGLE.down = false;
    }

    protected record Response(int status, JsonNode body, HttpResponse<String> raw) {
        public String text(String field) {
            return body.path(field).asString();
        }
    }

    protected Response get(String path, String bearer) {
        return send(request(path, bearer).GET());
    }

    protected Response delete(String path, String bearer) {
        return send(request(path, bearer).DELETE());
    }

    protected Response post(String path, Map<String, String> body) {
        return postRaw(path, JSON.writeValueAsString(body));
    }

    protected Response postRaw(String path, String json) {
        return send(request(path, null)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)));
    }

    protected HttpRequest.Builder request(String path, String bearer) {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        return bearer == null ? request : request.header("Authorization", "Bearer " + bearer);
    }

    protected Response send(HttpRequest.Builder request) {
        try {
            var response = HTTP.send(request.build(), HttpResponse.BodyHandlers.ofString());
            var body = response.body().isEmpty() ? JSON.createObjectNode() : JSON.readTree(response.body());
            return new Response(response.statusCode(), body, response);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    protected static String newSubject() {
        return "sub-" + UUID.randomUUID();
    }

    protected String nonce() {
        return get("/api/v1/auth/nonce", null).text("nonce");
    }

    protected Response signIn(String subject) {
        var claims = FakeGoogle.claims(subject, nonce(), clock.instant()).build();
        return postIdToken(FakeGoogle.sign(claims, FakeGoogle.KEY));
    }

    protected Response postIdToken(String idToken) {
        return post("/api/v1/auth/google", Map.of("idToken", idToken));
    }

    protected Response refresh(String refreshToken) {
        return post("/api/v1/auth/refresh", Map.of("refreshToken", refreshToken));
    }

    protected Response logout(String refreshToken) {
        return post("/api/v1/auth/logout", Map.of("refreshToken", refreshToken));
    }
}
