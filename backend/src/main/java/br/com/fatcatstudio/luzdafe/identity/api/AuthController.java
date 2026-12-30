package br.com.fatcatstudio.luzdafe.identity.api;

import br.com.fatcatstudio.luzdafe.identity.application.LoginNonceService;
import br.com.fatcatstudio.luzdafe.identity.application.Session;
import br.com.fatcatstudio.luzdafe.identity.application.SessionService;
import br.com.fatcatstudio.luzdafe.identity.application.SignInResult;
import br.com.fatcatstudio.luzdafe.identity.application.SignInService;
import br.com.fatcatstudio.luzdafe.shared.web.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
class AuthController {

    private final LoginNonceService nonces;
    private final SignInService signIn;
    private final SessionService sessions;

    @GetMapping("/nonce")
    NonceResponse nonce() {
        return new NonceResponse(nonces.issue());
    }

    @PostMapping("/google")
    SessionResponse signInWithGoogle(@Valid @RequestBody GoogleSignInRequest request) {
        return switch (signIn.signIn(request.idToken())) {
            case SignInResult.Success(var session) -> SessionResponse.of(session);
            case SignInResult.InvalidToken() -> throw new ApiException(
                    HttpStatus.UNAUTHORIZED, "INVALID_GOOGLE_TOKEN", "Não foi possível confirmar sua conta Google");
            case SignInResult.InvalidNonce() -> throw new ApiException(
                    HttpStatus.UNAUTHORIZED, "INVALID_NONCE", "Esta tentativa de login expirou. Tente de novo");
            case SignInResult.AccountBlocked() -> throw new ApiException(
                    HttpStatus.FORBIDDEN, "ACCOUNT_BLOCKED", "Esta conta está bloqueada");
            case SignInResult.ProviderUnavailable() -> throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE, "GOOGLE_UNAVAILABLE", "O login do Google está indisponível. Tente mais tarde");
        };
    }

    @PostMapping("/refresh")
    SessionResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return sessions.refresh(request.refreshToken()).map(SessionResponse::of).orElseThrow(() -> new ApiException(
                HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", "Sua sessão terminou. Entre de novo"));
    }

    /** Public: holding the refresh token is the proof, so signing out works with an expired access token. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@Valid @RequestBody RefreshTokenRequest request) {
        sessions.close(request.refreshToken());
    }

    record NonceResponse(String nonce) {}

    record GoogleSignInRequest(@NotBlank @Size(max = 4096) String idToken) {
        @Override
        public String toString() {
            return "GoogleSignInRequest[hidden]";
        }
    }

    record RefreshTokenRequest(@NotBlank @Size(max = 128) String refreshToken) {
        @Override
        public String toString() {
            return "RefreshTokenRequest[hidden]";
        }
    }

    record SessionResponse(String accessToken, String refreshToken, long expiresIn, UserResponse user) {

        static SessionResponse of(Session session) {
            return new SessionResponse(session.accessToken(), session.refreshToken(), session.expiresIn().toSeconds(),
                    new UserResponse(session.user().id(), session.user().displayName()));
        }

        @Override
        public String toString() {
            return "SessionResponse[hidden]";
        }
    }

    record UserResponse(UUID id, String displayName) {}
}
