package br.com.fatcatstudio.luzdafe.platform

import android.app.Activity
import android.app.Application
import android.content.MutableContextWrapper
import android.os.Bundle
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import br.com.fatcatstudio.luzdafe.core.platform.GoogleSignInClient
import br.com.fatcatstudio.luzdafe.core.platform.SignInResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.lang.ref.WeakReference

/**
 * Sign in with Google pelo Credential Manager, no fluxo de botão
 * (developer.android.com/identity/sign-in/credential-manager-siwg-implementation).
 * O seletor de contas precisa de uma Activity: guarda só uma referência fraca à que está na tela.
 *
 * @param webClientId client ID do tipo **Web** (o mesmo do backend), não o do tipo Android.
 */
class AndroidGoogleSignInClient(application: Application, private val webClientId: String) : GoogleSignInClient {

    private val credentials = CredentialManager.create(application)
    private var current = WeakReference<Activity>(null)

    init {
        application.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                current = WeakReference(activity)
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    override suspend fun signIn(nonce: String): SignInResult {
        if (webClientId.isBlank()) return SignInResult.NotConfigured
        val activity = current.get() ?: return SignInResult.Failed("no activity on screen")
        val option = GetSignInWithGoogleOption.Builder(webClientId).setNonce(nonce).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            val credential = credentials.getCredential(MutableContextWrapper(activity), request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                SignInResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                SignInResult.Failed("unexpected credential type")
            }
        } catch (_: GetCredentialCancellationException) {
            SignInResult.Cancelled
        } catch (e: GetCredentialException) {
            SignInResult.Failed(e.type)
        } catch (_: GoogleIdTokenParsingException) {
            SignInResult.Failed("unreadable Google ID token")
        }
    }

    override suspend fun clearCredentialState() {
        try {
            credentials.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: ClearCredentialException) {
            // Só afeta a sugestão de conta no próximo login; a sessão do app já terminou.
        }
    }
}
