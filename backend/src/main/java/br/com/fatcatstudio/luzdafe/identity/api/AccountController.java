package br.com.fatcatstudio.luzdafe.identity.api;

import br.com.fatcatstudio.luzdafe.identity.application.AccountService;
import br.com.fatcatstudio.luzdafe.shared.web.ApiException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
class AccountController {

    private final AccountService accounts;

    @GetMapping
    AccountResponse me(@AuthenticationPrincipal Jwt token) {
        return accounts.find(UUID.fromString(token.getSubject()))
                .map(account -> new AccountResponse(account.id(), account.displayName(), account.email()))
                .orElseThrow(AccountController::unauthenticated);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@AuthenticationPrincipal Jwt token) {
        if (!accounts.delete(UUID.fromString(token.getSubject()))) {
            throw unauthenticated();
        }
    }

    private static ApiException unauthenticated() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Entre na sua conta para continuar");
    }

    record AccountResponse(UUID id, String displayName, String email) {}
}
