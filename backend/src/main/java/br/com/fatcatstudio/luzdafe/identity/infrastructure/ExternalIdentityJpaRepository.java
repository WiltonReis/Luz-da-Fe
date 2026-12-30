package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.application.Account;
import br.com.fatcatstudio.luzdafe.identity.domain.IdentityProvider;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ExternalIdentityJpaRepository extends JpaRepository<ExternalIdentityEntity, UUID> {

    Optional<ExternalIdentityEntity> findByProviderAndSubject(IdentityProvider provider, String subject);

    @Query("""
            select new br.com.fatcatstudio.luzdafe.identity.application.Account(u.id, u.displayName, i.email, u.status)
            from ExternalIdentityEntity i join i.user u where u.id = :userId
            order by i.createdAt limit 1""")
    Optional<Account> findAccount(UUID userId);
}
