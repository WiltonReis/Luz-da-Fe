package br.com.fatcatstudio.luzdafe.identity.application;

import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Expired tokens and nonces are useless and personal data: they are not kept (docs/privacy.md). */
@Component
@RequiredArgsConstructor
public class ExpiredCredentialsCleanup {

    private final RefreshTokenRepository refreshTokens;
    private final LoginNonceRepository nonces;
    private final Clock clock;

    @Scheduled(cron = "0 15 * * * *")
    public void run() {
        var now = clock.instant();
        refreshTokens.deleteExpired(now);
        nonces.deleteExpired(now);
    }
}
