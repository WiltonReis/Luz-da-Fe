package br.com.fatcatstudio.luzdafe.identity.application;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("app.auth")
public record AuthProperties(@NotNull Duration refreshTokenTtl, @NotNull Duration nonceTtl, @Valid @NotNull Google google) {

    /** {@code clientId} is the <b>Web</b> client ID, the audience expected in the ID token. */
    public record Google(@NotBlank String clientId, @NotNull URI jwkSetUri) {}
}
