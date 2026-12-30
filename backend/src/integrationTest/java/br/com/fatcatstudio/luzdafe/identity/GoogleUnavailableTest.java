package br.com.fatcatstudio.luzdafe.identity;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.fatcatstudio.luzdafe.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

/** Own context: the key set must not be cached yet. */
@DirtiesContext
@TestPropertySource(properties = "spring.application.name=google-unavailable")
class GoogleUnavailableTest extends IntegrationTest {

    @Test
    void saysTheProviderIsDownAndKeepsTheNonceForTheNextTry() {
        GOOGLE.down = true;
        var response = signIn(newSubject());
        assertThat(response.status()).isEqualTo(503);
        assertThat(response.text("code")).isEqualTo("GOOGLE_UNAVAILABLE");

        GOOGLE.down = false;
        assertThat(signIn(newSubject()).status()).isEqualTo(200);
    }
}
