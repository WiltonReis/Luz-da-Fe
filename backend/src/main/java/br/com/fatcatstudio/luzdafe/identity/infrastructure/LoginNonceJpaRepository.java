package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

interface LoginNonceJpaRepository extends JpaRepository<LoginNonceEntity, String> {

    @Modifying
    @Query("""
            update LoginNonceEntity n set n.usedAt = :now
            where n.nonceHash = :nonceHash and n.usedAt is null and n.expiresAt > :now""")
    int consume(String nonceHash, Instant now);

    @Modifying
    @Query("delete from LoginNonceEntity n where n.expiresAt <= :now")
    void deleteExpired(Instant now);
}
