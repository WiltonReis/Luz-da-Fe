package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.domain.ExternalIdentity;
import br.com.fatcatstudio.luzdafe.identity.domain.IdentityProvider;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "external_identities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class ExternalIdentityEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    private IdentityProvider provider;

    private String subject;
    private String email;
    private boolean emailVerified;
    private Instant createdAt;

    ExternalIdentityEntity(UserEntity user, ExternalIdentity identity, Instant now) {
        this.user = user;
        this.provider = identity.provider();
        this.subject = identity.subject();
        this.createdAt = now;
        updateEmail(identity.email());
    }

    /** Only identities whose e-mail the provider verified reach this point. */
    void updateEmail(String email) {
        this.email = email;
        this.emailVerified = true;
    }
}
