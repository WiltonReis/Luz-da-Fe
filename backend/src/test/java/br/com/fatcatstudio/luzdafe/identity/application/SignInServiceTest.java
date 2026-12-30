package br.com.fatcatstudio.luzdafe.identity.application;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.fatcatstudio.luzdafe.identity.application.ExternalIdentityVerifier.Result;
import org.junit.jupiter.api.Test;

class SignInServiceTest {

    private final IdentityFixture fixture = new IdentityFixture();

    @Test
    void opensASessionForAVerifiedIdentityWithAFreshNonce() {
        fixture.verifier.result = new Result.Verified(IdentityFixture.ANA, fixture.nonces.issue());

        var result = fixture.signIn.signIn("token");

        assertThat(result).isInstanceOfSatisfying(SignInResult.Success.class,
                success -> assertThat(success.session().user().displayName()).isEqualTo("Ana"));
    }

    @Test
    void rejectsAReplayedToken() {
        fixture.verifier.result = new Result.Verified(IdentityFixture.ANA, fixture.nonces.issue());
        fixture.signIn.signIn("token");

        assertThat(fixture.signIn.signIn("token")).isInstanceOf(SignInResult.InvalidNonce.class);
    }

    @Test
    void createsNoUserWhenTheNonceWasNotIssuedByUs() {
        fixture.verifier.result = new Result.Verified(IdentityFixture.ANA, "made-up");

        assertThat(fixture.signIn.signIn("token")).isInstanceOf(SignInResult.InvalidNonce.class);
        assertThat(fixture.users.byId).isEmpty();
    }

    @Test
    void rejectsAnInvalidToken() {
        fixture.verifier.result = new Result.Invalid();

        assertThat(fixture.signIn.signIn("token")).isInstanceOf(SignInResult.InvalidToken.class);
    }

    @Test
    void reportsAnUnavailableProviderInsteadOfBlamingTheToken() {
        fixture.verifier.result = new Result.Unavailable();

        assertThat(fixture.signIn.signIn("token")).isInstanceOf(SignInResult.ProviderUnavailable.class);
    }

    @Test
    void rejectsABlockedAccount() {
        fixture.users.block(fixture.users.findOrCreate(IdentityFixture.ANA, fixture.clock.instant()).id());
        fixture.verifier.result = new Result.Verified(IdentityFixture.ANA, fixture.nonces.issue());

        assertThat(fixture.signIn.signIn("token")).isInstanceOf(SignInResult.AccountBlocked.class);
        assertThat(fixture.refreshTokens.byHash).isEmpty();
    }
}
