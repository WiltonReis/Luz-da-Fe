package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.application.AuthProperties;
import br.com.fatcatstudio.luzdafe.identity.application.ExternalIdentityVerifier;
import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.IdentityProvider;
import java.time.Clock;
import java.time.Duration;
import java.util.Set;
import java.util.function.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * Checks what Google requires (developers.google.com/identity/gsi/web/guides/verify-google-id-token):
 * signature by Google's published keys, {@code aud}, {@code iss} and {@code exp}, plus a verified e-mail.
 */
@Slf4j
@Component
class GoogleIdentityVerifier implements ExternalIdentityVerifier {

    private static final Set<String> ISSUERS = Set.of("https://accounts.google.com", "accounts.google.com");
    private static final Duration CLOCK_SKEW = Duration.ofSeconds(60);
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int MAX_NAME_LENGTH = 100;

    private final JwtDecoder decoder;

    GoogleIdentityVerifier(AuthProperties properties, Clock clock) {
        var requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(TIMEOUT);
        requests.setReadTimeout(TIMEOUT);
        var google = NimbusJwtDecoder.withJwkSetUri(properties.google().jwkSetUri().toString())
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .restOperations(new RestTemplate(requests))
                .build();
        google.setJwtValidator(validator(properties.google().clientId(), clock));
        this.decoder = google;
    }

    private static OAuth2TokenValidator<Jwt> validator(String clientId, Clock clock) {
        var timestamps = new JwtTimestampValidator(CLOCK_SKEW);
        timestamps.setClock(clock);
        return new DelegatingOAuth2TokenValidator<>(
                timestamps,
                new JwtClaimValidator<Object>("exp", exp -> exp != null), // The timestamp validator accepts its absence.
                new JwtClaimValidator<Object>("iss", iss -> iss != null && ISSUERS.contains(iss.toString())),
                new JwtAudienceValidator(clientId),
                new JwtClaimValidator<Object>("sub", present()),
                new JwtClaimValidator<Object>("email", present()),
                new JwtClaimValidator<Object>("email_verified", Boolean.TRUE::equals));
    }

    private static Predicate<Object> present() {
        return claim -> claim instanceof String text && !text.isBlank();
    }

    @Override
    public Result verify(String idToken) {
        try {
            var token = decoder.decode(idToken);
            var identity = new ExternalIdentity(
                    IdentityProvider.GOOGLE, token.getSubject(), token.getClaimAsString("email"), displayName(token));
            return new Result.Verified(identity, token.getClaimAsString("nonce"));
        } catch (BadJwtException e) {
            return new Result.Invalid();
        } catch (JwtException e) {
            log.warn("Google key set unavailable", e);
            return new Result.Unavailable();
        }
    }

    private static String displayName(Jwt token) {
        var name = token.getClaimAsString("name");
        if (name == null || name.isBlank()) {
            return null;
        }
        var trimmed = name.strip();
        return trimmed.length() <= MAX_NAME_LENGTH ? trimmed : trimmed.substring(0, MAX_NAME_LENGTH);
    }
}
