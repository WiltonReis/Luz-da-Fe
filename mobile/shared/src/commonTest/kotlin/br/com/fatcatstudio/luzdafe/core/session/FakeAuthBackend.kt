package br.com.fatcatstudio.luzdafe.core.session

import br.com.fatcatstudio.luzdafe.core.network.AuthApi
import br.com.fatcatstudio.luzdafe.core.platform.GoogleSignInClient
import br.com.fatcatstudio.luzdafe.core.platform.SecureTokenStorage
import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.yield
import kotlinx.io.IOException

/** Backend em memória com as mesmas regras do real: nonce, rotação e reuso de refresh token. */
class FakeAuthBackend {
    var offline = false

    /** Resposta forçada para `POST /auth/google` (código de erro) ou `null` para aceitar. */
    var signInError: Pair<Int, String>? = null
    var displayName: String? = "Ana"
    var accountExists = true
    var expiredAccessTokens = setOf<String>()
    var liveRefreshToken: String? = null
    var refreshCount = 0
    val receivedIdTokens = mutableListOf<String>()

    private var issued = 0

    val api = AuthApi(
        HttpClient(MockEngine { request -> if (offline) throw IOException("offline") else handle(request) }),
        baseUrl = "https://api.test",
    )

    private suspend fun MockRequestHandleScope.handle(request: HttpRequestData): HttpResponseData {
        val body = (request.body as? TextContent)?.text.orEmpty()
        yield()
        return when (request.method.value + " " + request.url.encodedPath) {
            "GET /api/v1/auth/nonce" -> json("""{"nonce":"nonce-1"}""")
            "POST /api/v1/auth/google" -> {
                receivedIdTokens += body
                signInError?.let { (status, code) -> error(status, code) } ?: session()
            }
            "POST /api/v1/auth/refresh" -> {
                refreshCount++
                if (accountExists && liveRefreshToken != null && "\"$liveRefreshToken\"" in body) session() else error(401, "INVALID_REFRESH_TOKEN")
            }
            "POST /api/v1/auth/logout" -> {
                if ("\"$liveRefreshToken\"" in body) liveRefreshToken = null
                respond("", HttpStatusCode.NoContent)
            }
            "DELETE /api/v1/users/me" -> {
                val token = request.headers[HttpHeaders.Authorization]?.removePrefix("Bearer ")
                if (token == null || token in expiredAccessTokens) return error(401, "UNAUTHENTICATED")
                accountExists = false
                respond("", HttpStatusCode.NoContent)
            }
            else -> error(404, "NOT_FOUND")
        }
    }

    private fun MockRequestHandleScope.session(): HttpResponseData {
        issued++
        liveRefreshToken = "refresh-$issued"
        val name = displayName?.let { "\"$it\"" } ?: "null"
        return json(
            """{"accessToken":"access-$issued","refreshToken":"refresh-$issued","expiresIn":900,
               "user":{"id":"u1","displayName":$name},"someFutureField":1}""",
        )
    }

    private fun MockRequestHandleScope.json(body: String) =
        respond(body, headers = headersOf(HttpHeaders.ContentType, "application/json"))

    private fun MockRequestHandleScope.error(status: Int, code: String) =
        respond("""{"status":$status,"code":"$code"}""", HttpStatusCode.fromValue(status))
}

class FakeGoogleSignIn(var result: SignInResult = SignInResult.Success("google-id-token")) : GoogleSignInClient {
    var receivedNonce: String? = null
    var cleared = 0

    override suspend fun signIn(nonce: String): SignInResult {
        receivedNonce = nonce
        return result
    }

    override suspend fun clearCredentialState() {
        cleared++
    }
}

class FakeTokenStorage(var value: String? = null) : SecureTokenStorage {
    override suspend fun read() = value
    override suspend fun write(value: String) {
        this.value = value
    }
    override suspend fun clear() {
        value = null
    }
}
