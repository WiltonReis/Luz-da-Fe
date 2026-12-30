package br.com.fatcatstudio.luzdafe.core.session

import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionManagerTest {

    private val backend = FakeAuthBackend()
    private val google = FakeGoogleSignIn()
    private val storage = FakeTokenStorage()
    private val store = SessionStore()
    private val manager = SessionManager(backend.api, google, storage, store)

    /** Reabre o app: mesma gravação no aparelho, memória nova. */
    private fun reopened(store: SessionStore = SessionStore()) = SessionManager(backend.api, google, storage, store)

    @Test
    fun signsInWithTheNonceFromTheBackendAndTheTokenFromGoogle() = runTest {
        assertEquals(SignInOutcome.SIGNED_IN, manager.signIn())

        assertEquals("nonce-1", google.receivedNonce)
        assertTrue("google-id-token" in backend.receivedIdTokens.single())
        assertEquals(UserSession("Ana"), store.session.value)
    }

    @Test
    fun acceptsAnAccountWithoutName() = runTest {
        backend.displayName = null

        manager.signIn()

        assertEquals(UserSession(null), store.session.value)
    }

    @Test
    fun staysSignedOutWhenTheBackendRefusesTheGoogleToken() = runTest {
        backend.signInError = 401 to "INVALID_GOOGLE_TOKEN"

        assertEquals(SignInOutcome.FAILED, manager.signIn())

        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun tellsWhyTheSignInDidNotHappen() = runTest {
        google.result = SignInResult.Cancelled
        assertEquals(SignInOutcome.CANCELLED, manager.signIn())
        google.result = SignInResult.NotConfigured
        assertEquals(SignInOutcome.NOT_CONFIGURED, manager.signIn())
        google.result = SignInResult.Failed("no provider")
        assertEquals(SignInOutcome.FAILED, manager.signIn())

        google.result = SignInResult.Success("google-id-token")
        backend.signInError = 403 to "ACCOUNT_BLOCKED"
        assertEquals(SignInOutcome.BLOCKED, manager.signIn())
        backend.offline = true
        assertEquals(SignInOutcome.OFFLINE, manager.signIn())
        assertNull(store.session.value)
    }

    @Test
    fun sessionSurvivesReopeningTheAppOffline() = runTest {
        manager.signIn()
        backend.offline = true
        val newStore = SessionStore()

        reopened(newStore).restore()

        assertEquals(UserSession("Ana"), newStore.session.value)
    }

    @Test
    fun ignoresAnUnreadableSavedSession() = runTest {
        storage.value = "garbage"

        manager.restore()

        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun signOutEndsTheSessionHereAndInTheBackend() = runTest {
        manager.signIn()

        manager.signOut()

        assertNull(store.session.value)
        assertNull(storage.value)
        assertNull(backend.liveRefreshToken)
        assertEquals(1, google.cleared)
    }

    @Test
    fun signOutWorksOffline() = runTest {
        manager.signIn()
        backend.offline = true

        manager.signOut()

        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun deletesTheAccount() = runTest {
        manager.signIn()

        assertEquals(DeleteAccountOutcome.DELETED, manager.deleteAccount())

        assertEquals(false, backend.accountExists)
        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun renewsAnExpiredAccessTokenAndSavesTheNewSession() = runTest {
        manager.signIn()
        backend.expiredAccessTokens = setOf("access-1")
        val app = reopened().apply { restore() }

        assertEquals(DeleteAccountOutcome.DELETED, app.deleteAccount())

        assertEquals(1, backend.refreshCount)
    }

    @Test
    fun keepsTheRotatedTokenWhenTheRetryFails() = runTest {
        manager.signIn()
        backend.expiredAccessTokens = setOf("access-1", "access-2")

        assertEquals(DeleteAccountOutcome.FAILED, manager.deleteAccount())

        assertTrue("refresh-2" in assertNotNull(storage.value))
    }

    @Test
    fun signsOutWhenTheSessionCanNoLongerBeRenewed() = runTest {
        manager.signIn()
        backend.expiredAccessTokens = setOf("access-1")
        backend.liveRefreshToken = null

        assertEquals(DeleteAccountOutcome.SESSION_EXPIRED, manager.deleteAccount())

        assertNull(store.session.value)
        assertNull(storage.value)
    }

    @Test
    fun keepsTheSessionWhenOffline() = runTest {
        manager.signIn()
        backend.offline = true

        assertEquals(DeleteAccountOutcome.OFFLINE, manager.deleteAccount())

        assertNotNull(store.session.value)
        assertNotNull(storage.value)
    }
}
