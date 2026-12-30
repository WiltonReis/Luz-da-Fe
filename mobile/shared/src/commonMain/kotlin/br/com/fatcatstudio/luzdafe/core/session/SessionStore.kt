package br.com.fatcatstudio.luzdafe.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [displayName] é `null` quando o Google não informa um nome. */
data class UserSession(val displayName: String?)

/** Quem está conectado, para a UI. Os tokens ficam no [SessionManager], nunca aqui. */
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
