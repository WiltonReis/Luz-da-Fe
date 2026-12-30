package br.com.fatcatstudio.luzdafe.shared.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;
import org.springframework.validation.annotation.Validated;

/** {@code signingKey}: RSA private key in PKCS#8 PEM ({@code file:...} or {@code base64:...}). */
@Validated
@ConfigurationProperties("app.jwt")
public record JwtProperties(
        @NotNull Resource signingKey,
        @NotBlank String issuer,
        @NotBlank String audience,
        @NotNull Duration accessTokenTtl) {}
