package br.com.fatcatstudio.luzdafe.core.session

import br.com.fatcatstudio.luzdafe.core.network.ApiResult
import br.com.fatcatstudio.luzdafe.core.network.AuthApi
import br.com.fatcatstudio.luzdafe.core.network.SessionDto
import br.com.fatcatstudio.luzdafe.core.platform.GoogleSignInClient
import br.com.fatcatstudio.luzdafe.core.platform.SecureTokenStorage
import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class SignInOutcome { SIGNED_IN, CANCELLED, OFFLINE, BLOCKED, NOT_CONFIGURED, FAILED }

/** O que mostrar à pessoa; `null` se entrou ou se ela mesma desistiu. */
fun SignInOutcome.asProblem(): SignInOutcome? =
    takeIf { it != SignInOutcome.SIGNED_IN && it != SignInOutcome.CANCELLED }

enum class DeleteAccountOutcome { DELETED, OFFLINE, SESSION_EXPIRED, FAILED }

/**
 * Sessão do usuário: login com Google validado no backend, renovação e saída (docs/authentication.md).
 * O app só se considera conectado depois que o backend aceita o token do Google.
 */
class SessionManager(
    private val api: AuthApi,
    private val google: GoogleSignInClient,
    private val storage: SecureTokenStorage,
    private val store: SessionStore,
) {
    /** Uma mudança de sessão por vez: dois refreshes com o mesmo token derrubariam a sessão no backend. */
    private val mutex = Mutex()
    private var current: SavedSession? = null

    /** Recupera a sessão gravada ao abrir o app, sem depender de internet. */
    suspend fun restore() = mutex.withLock {
        val saved = storage.read() ?: return@withLock
        try {
            val session = Json.decodeFromString<SavedSession>(saved)
            current = session
            store.signedIn(UserSession(session.displayName))
        } catch (_: IllegalArgumentException) {
            storage.clear()
        }
    }

    suspend fun signIn(): SignInOutcome = mutex.withLock {
        val nonce = when (val result = api.nonce()) {
            is ApiResult.Success -> result.value
            is ApiResult.Rejected -> return@withLock SignInOutcome.FAILED
            ApiResult.Unreachable -> return@withLock SignInOutcome.OFFLINE
        }
        val idToken = when (val result = google.signIn(nonce)) {
            is SignInResult.Success -> result.idToken
            SignInResult.Cancelled -> return@withLock SignInOutcome.CANCELLED
            SignInResult.NotConfigured -> return@withLock SignInOutcome.NOT_CONFIGURED
            is SignInResult.Failed -> return@withLock SignInOutcome.FAILED
        }
        withContext(NonCancellable) {
            when (val result = api.signIn(idToken)) {
                is ApiResult.Success -> {
                    open(result.value)
                    SignInOutcome.SIGNED_IN
                }
                is ApiResult.Rejected ->
                    if (result.code == "ACCOUNT_BLOCKED") SignInOutcome.BLOCKED else SignInOutcome.FAILED
                ApiResult.Unreachable -> SignInOutcome.OFFLINE
            }
        }
    }

    /** Sai neste aparelho mesmo sem internet; o backend é avisado quando possível. */
    suspend fun signOut() = mutex.withLock {
        withContext(NonCancellable) {
            val refreshToken = current?.refreshToken
            forget()
            if (refreshToken != null) api.logout(refreshToken)
        }
    }

    suspend fun deleteAccount(): DeleteAccountOutcome = mutex.withLock {
        withContext(NonCancellable) {
            when (val result = authenticated(api::deleteAccount)) {
                is ApiResult.Success -> {
                    forget()
                    DeleteAccountOutcome.DELETED
                }
                is ApiResult.Rejected ->
                    if (current == null) DeleteAccountOutcome.SESSION_EXPIRED else DeleteAccountOutcome.FAILED
                ApiResult.Unreachable -> DeleteAccountOutcome.OFFLINE
            }
        }
    }

    /** Chama com o access token e, se ele venceu, renova a sessão e tenta mais uma vez. Exige o [mutex]. */
    private suspend fun <T> authenticated(call: suspend (accessToken: String) -> ApiResult<T>): ApiResult<T> {
        val session = current ?: return ApiResult.Rejected(UNAUTHORIZED, null)
        val first = call(session.accessToken)
        if (first !is ApiResult.Rejected || first.status != UNAUTHORIZED) return first
        return when (val renewed = api.refresh(session.refreshToken)) {
            is ApiResult.Success -> {
                open(renewed.value)
                call(renewed.value.accessToken)
            }
            is ApiResult.Rejected -> {
                if (renewed.status == UNAUTHORIZED) forget()
                renewed
            }
            ApiResult.Unreachable -> ApiResult.Unreachable
        }
    }

    private suspend fun open(session: SessionDto) {
        val saved = SavedSession(session.accessToken, session.refreshToken, session.user.displayName)
        current = saved
        store.signedIn(UserSession(saved.displayName))
        try {
            storage.write(Json.encodeToString(saved))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Sem gravar, a sessão vale até o app fechar. A gravada antes já foi trocada no backend.
            storage.clear()
        }
    }

    private suspend fun forget() {
        current = null
        store.signOut()
        storage.clear()
        google.clearCredentialState()
    }

    private companion object {
        const val UNAUTHORIZED = 401
    }
}

@Serializable
private class SavedSession(val accessToken: String, val refreshToken: String, val displayName: String?)
