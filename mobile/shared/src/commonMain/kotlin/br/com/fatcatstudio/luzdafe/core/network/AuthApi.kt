package br.com.fatcatstudio.luzdafe.core.network

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>

    /** O backend respondeu com erro; [code] é o código estável do contrato (docs/api.md). */
    data class Rejected(val status: Int, val code: String?) : ApiResult<Nothing>

    /** Sem internet, tempo esgotado ou resposta que não é do nosso backend. */
    data object Unreachable : ApiResult<Nothing>
}

@Serializable
data class SessionDto(val accessToken: String, val refreshToken: String, val user: UserDto) {
    override fun toString() = "SessionDto(hidden)"
}

@Serializable
data class UserDto(val id: String, val displayName: String? = null)

/** Endpoints de conta e sessão do backend. Não registra nada em log: os corpos carregam tokens. */
class AuthApi(private val http: HttpClient, private val baseUrl: String) {

    suspend fun nonce(): ApiResult<String> =
        call({ json.decodeFromString<NonceDto>(it).nonce }) { http.get("$baseUrl/api/v1/auth/nonce") }

    suspend fun signIn(idToken: String): ApiResult<SessionDto> = call(::session) {
        http.post("$baseUrl/api/v1/auth/google") { setBody(jsonBody(GoogleSignInDto(idToken))) }
    }

    suspend fun refresh(refreshToken: String): ApiResult<SessionDto> = call(::session) {
        http.post("$baseUrl/api/v1/auth/refresh") { setBody(jsonBody(RefreshTokenDto(refreshToken))) }
    }

    suspend fun logout(refreshToken: String): ApiResult<Unit> = call({ }) {
        http.post("$baseUrl/api/v1/auth/logout") { setBody(jsonBody(RefreshTokenDto(refreshToken))) }
    }

    suspend fun deleteAccount(accessToken: String): ApiResult<Unit> = call({ }) {
        http.delete("$baseUrl/api/v1/users/me") { header(HttpHeaders.Authorization, "Bearer $accessToken") }
    }

    private fun session(body: String) = json.decodeFromString<SessionDto>(body)

    private inline fun <reified T> jsonBody(value: T) =
        TextContent(json.encodeToString(value), ContentType.Application.Json)

    private suspend fun <T> call(parse: (String) -> T, request: suspend () -> HttpResponse): ApiResult<T> = try {
        val response = request()
        val body = response.bodyAsText()
        if (response.status.isSuccess()) {
            ApiResult.Success(parse(body))
        } else {
            ApiResult.Rejected(response.status.value, errorCode(body))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        // Falha de rede ou corpo inesperado (ex.: página de login de um Wi-Fi público).
        ApiResult.Unreachable
    }

    private fun errorCode(body: String): String? = try {
        json.decodeFromString<ProblemDto>(body).code
    } catch (_: IllegalArgumentException) {
        null
    }

    private companion object {
        /** O contrato só cresce: campos novos não podem quebrar apps antigos. */
        val json = Json { ignoreUnknownKeys = true }
    }
}

@Serializable
private data class NonceDto(val nonce: String)

@Serializable
private class GoogleSignInDto(val idToken: String)

@Serializable
private class RefreshTokenDto(val refreshToken: String)

@Serializable
private data class ProblemDto(val code: String? = null)
