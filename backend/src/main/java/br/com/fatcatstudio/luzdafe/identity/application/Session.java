package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.User;
import java.time.Duration;

/** Tokens of an open session. The values leave the server only once, in the response. */
public record Session(String accessToken, String refreshToken, Duration expiresIn, User user) {

    @Override
    public String toString() {
        return "Session[user=" + user.id() + "]";
    }
}
