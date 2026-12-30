package br.com.fatcatstudio.luzdafe.feature.settings

import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import br.com.fatcatstudio.luzdafe.core.session.DeleteAccountOutcome
import br.com.fatcatstudio.luzdafe.core.session.FakeAuthBackend
import br.com.fatcatstudio.luzdafe.core.session.FakeGoogleSignIn
import br.com.fatcatstudio.luzdafe.core.session.FakeTokenStorage
import br.com.fatcatstudio.luzdafe.core.session.SessionManager
import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.core.session.SignInOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val backend = FakeAuthBackend()
    private val google = FakeGoogleSignIn()
    private val store = SessionStore()
    private var cleared = 0
    private val viewModel = AccountViewModel(
        SessionManager(backend.api, google, FakeTokenStorage(), store),
        clearLocalData = { cleared++ },
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun awaitIdle() = viewModel.uiState.first { !it.isBusy }

    @Test
    fun signsIn() = runTest(dispatcher) {
        viewModel.signIn()
        assertTrue(viewModel.uiState.value.isBusy)
        awaitIdle()

        assertNotNull(store.session.value)
        assertNull(viewModel.uiState.value.signInProblem)
    }

    @Test
    fun ignoresASecondTapWhileSigningIn() = runTest(dispatcher) {
        viewModel.signIn()
        viewModel.signIn()
        awaitIdle()

        assertEquals(1, backend.receivedIdTokens.size)
    }

    @Test
    fun showsTheProblemAndClearsItOnTheNextTry() = runTest(dispatcher) {
        backend.offline = true
        viewModel.signIn()
        awaitIdle()
        assertEquals(SignInOutcome.OFFLINE, viewModel.uiState.value.signInProblem)

        backend.offline = false
        viewModel.signIn()
        awaitIdle()
        assertNull(viewModel.uiState.value.signInProblem)
    }

    @Test
    fun cancellingIsNotAProblem() = runTest(dispatcher) {
        google.result = SignInResult.Cancelled
        viewModel.signIn()
        assertTrue(viewModel.uiState.value.isBusy)
        awaitIdle()

        assertNull(viewModel.uiState.value.signInProblem)
    }

    @Test
    fun signingOutKeepsFavoritesOnTheDevice() = runTest(dispatcher) {
        viewModel.signIn()
        awaitIdle()

        viewModel.signOut()
        awaitIdle()

        assertNull(store.session.value)
        assertEquals(1, google.cleared)
        assertEquals(0, cleared)
    }

    @Test
    fun deletingTheAccountAlsoClearsTheDevice() = runTest(dispatcher) {
        viewModel.signIn()
        awaitIdle()

        viewModel.deleteAccount()
        awaitIdle()

        assertEquals(1, cleared)
        assertNull(viewModel.uiState.value.deleteProblem)
    }

    @Test
    fun keepsLocalDataWhenTheAccountWasNotDeleted() = runTest(dispatcher) {
        viewModel.signIn()
        awaitIdle()
        backend.offline = true

        viewModel.deleteAccount()
        awaitIdle()

        assertEquals(0, cleared)
        assertEquals(DeleteAccountOutcome.OFFLINE, viewModel.uiState.value.deleteProblem)
    }
}
