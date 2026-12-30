package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.application.ExternalIdentityVerifier.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SignInService {

    private final ExternalIdentityVerifier verifier;
    private final LoginNonceService nonces;
    private final SessionService sessions;

    public SignInResult signIn(String idToken) {
        return switch (verifier.verify(idToken)) {
            case Result.Invalid() -> new SignInResult.InvalidToken();
            case Result.Unavailable() -> new SignInResult.ProviderUnavailable();
            // The nonce is burned only by an authentic token, so nobody can spend someone else's.
            case Result.Verified(var identity, var nonce) -> nonces.consume(nonce)
                    ? sessions.open(identity).<SignInResult>map(SignInResult.Success::new).orElseGet(SignInResult.AccountBlocked::new)
                    : new SignInResult.InvalidNonce();
        };
    }
}
