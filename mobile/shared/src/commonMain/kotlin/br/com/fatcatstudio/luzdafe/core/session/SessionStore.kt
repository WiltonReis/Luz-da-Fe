package br.com.fatcatstudio.luzdafe.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(val displayName: String)

/** Protótipo: sessão em memória. Real: tokens do backend em SecureTokenStorage (docs/authentication.md). */
class SessionStore {
    private val state = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = state.asStateFlow()

    fun signedIn(session: UserSession) {
        state.value = session
    }

    fun signOut() {
        state.value = null
    }
}
