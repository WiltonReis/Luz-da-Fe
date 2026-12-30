package br.com.fatcatstudio.luzdafe.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fatcatstudio.luzdafe.core.session.DeleteAccountOutcome
import br.com.fatcatstudio.luzdafe.core.session.SessionManager
import br.com.fatcatstudio.luzdafe.core.session.SignInOutcome
import br.com.fatcatstudio.luzdafe.core.session.asProblem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AccountUiState(
    val isBusy: Boolean = false,
    val signInProblem: SignInOutcome? = null,
    val deleteProblem: DeleteAccountOutcome? = null,
)

/** Entrar, sair e excluir a conta (Perfil). */
class AccountViewModel(
    private val sessions: SessionManager,
    /** Apaga do aparelho o que era da conta: favoritos, playlists e plano. */
    private val clearLocalData: () -> Unit,
) : ViewModel() {

    private val state = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = state.asStateFlow()

    fun signIn() = launchOnce {
        val outcome = sessions.signIn()
        AccountUiState(signInProblem = outcome.asProblem())
    }

    /** Favoritos e playlists ficam: ainda não são sincronizados, apagá-los seria perdê-los. */
    fun signOut() = launchOnce {
        sessions.signOut()
        AccountUiState()
    }

    fun deleteAccount() = launchOnce {
        val outcome = sessions.deleteAccount()
        if (outcome == DeleteAccountOutcome.DELETED) clearLocalData()
        AccountUiState(deleteProblem = outcome.takeIf { it != DeleteAccountOutcome.DELETED })
    }

    private fun launchOnce(action: suspend () -> AccountUiState) {
        if (state.value.isBusy) return
        state.value = AccountUiState(isBusy = true)
        viewModelScope.launch { state.value = action() }
    }
}
