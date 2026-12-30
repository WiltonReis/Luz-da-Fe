package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.OpaqueToken;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Single-use value that ties a Google ID token to one sign-in attempt, so a captured token cannot be replayed. */
@Service
@RequiredArgsConstructor
public class LoginNonceService {

    private final LoginNonceRepository nonces;
    private final AuthProperties properties;
    private final Clock clock;

    public String issue() {
        var nonce = OpaqueToken.generate();
        nonces.add(nonce.hash(), clock.instant().plus(properties.nonceTtl()));
        return nonce.value();
    }

    public boolean consume(String nonce) {
        return nonce != null && nonces.consume(new OpaqueToken(nonce).hash(), clock.instant());
    }
}
