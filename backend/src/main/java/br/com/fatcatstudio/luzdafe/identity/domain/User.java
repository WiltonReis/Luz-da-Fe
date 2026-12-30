package br.com.fatcatstudio.luzdafe.identity.domain;

import java.util.Set;
import java.util.UUID;

/** {@code displayName} may be {@code null}: the provider does not always send a name. */
public record User(UUID id, String displayName, UserStatus status, Set<Role> roles) {

    public User {
        roles = Set.copyOf(roles);
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
