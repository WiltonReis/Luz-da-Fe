package br.com.fatcatstudio.luzdafe.identity.infrastructure;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "login_nonces")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class LoginNonceEntity {

    @Id
    private String nonceHash;

    private Instant expiresAt;
    private Instant usedAt;

    LoginNonceEntity(String nonceHash, Instant expiresAt) {
        this.nonceHash = nonceHash;
        this.expiresAt = expiresAt;
    }
}
