package br.com.fatcatstudio.luzdafe.identity.application;

import br.com.fatcatstudio.luzdafe.identity.domain.User;
import br.com.fatcatstudio.luzdafe.identity.domain.UserStatus;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository users;

    /** Empty when the account was deleted or blocked, even if the access token is still valid. */
    public Optional<Account> find(UUID userId) {
        return users.findAccount(userId).filter(account -> account.status() == UserStatus.ACTIVE);
    }

    /**
     * {@code false} when there is no active account. A blocked person cannot delete the account by
     * themselves: signing in again would create a new one, without the block.
     */
    @Transactional
    public boolean delete(UUID userId) {
        var active = users.lockById(userId).filter(User::isActive);
        active.ifPresent(user -> users.delete(user.id()));
        return active.isPresent();
    }
}
