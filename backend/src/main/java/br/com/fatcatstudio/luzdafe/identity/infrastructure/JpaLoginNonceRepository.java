package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.application.LoginNonceRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
class JpaLoginNonceRepository implements LoginNonceRepository {

    private final LoginNonceJpaRepository nonces;

    @Override
    public void add(String nonceHash, Instant expiresAt) {
        nonces.save(new LoginNonceEntity(nonceHash, expiresAt));
    }

    @Override
    public boolean consume(String nonceHash, Instant now) {
        return nonces.consume(nonceHash, now) == 1;
    }

    @Override
    public void deleteExpired(Instant now) {
        nonces.deleteExpired(now);
    }
}
