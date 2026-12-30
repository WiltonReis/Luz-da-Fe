package br.com.fatcatstudio.luzdafe.identity.application;

public sealed interface SignInResult {

    record Success(Session session) implements SignInResult {}

    record InvalidToken() implements SignInResult {}

    record InvalidNonce() implements SignInResult {}

    record AccountBlocked() implements SignInResult {}

    record ProviderUnavailable() implements SignInResult {}
}
