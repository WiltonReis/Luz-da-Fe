package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.domain.RefreshToken;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class RefreshTokenEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private UUID userId;
    private UUID familyId;
    private String tokenHash;
    private UUID replacedBy;
    private Instant expiresAt;
    private Instant revokedAt;
    private Instant createdAt;

    RefreshTokenEntity(UUID userId, UUID familyId, String tokenHash, Instant createdAt, Instant expiresAt) {
        this.userId = userId;
        this.familyId = familyId;
        this.tokenHash = tokenHash;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    RefreshToken toDomain() {
        return new RefreshToken(id, userId, familyId, expiresAt, revokedAt);
    }
}
