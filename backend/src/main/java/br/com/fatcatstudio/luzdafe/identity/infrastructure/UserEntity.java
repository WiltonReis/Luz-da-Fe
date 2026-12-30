package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import br.com.fatcatstudio.luzdafe.identity.domain.Role;
import br.com.fatcatstudio.luzdafe.identity.domain.User;
import br.com.fatcatstudio.luzdafe.identity.domain.UserStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class UserEntity {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private String displayName;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();

    private Instant createdAt;
    private Instant updatedAt;

    UserEntity(String displayName, Instant now) {
        this.displayName = displayName;
        this.status = UserStatus.ACTIVE;
        this.roles.add(Role.USER);
        this.createdAt = now;
        this.updatedAt = now;
    }

    User toDomain() {
        return new User(id, displayName, status, roles);
    }
}
