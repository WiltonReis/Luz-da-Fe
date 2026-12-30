package br.com.fatcatstudio.luzdafe.platform

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import br.com.fatcatstudio.luzdafe.app.AppContainer
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import kotlin.time.Instant

/** Configuração por build type, vinda do `androidApp` (docs/google-login-setup.md). */
data class BackendConfig(val apiBaseUrl: String, val googleWebClientId: String)

fun createAndroidAppContainer(application: Application, config: BackendConfig): AppContainer {
    val appContext: Context = application
    return AppContainer(
        shareLauncher = AndroidShareLauncher(appContext),
        applicationId = appContext.packageName,
        installedAt = Instant.fromEpochMilliseconds(firstInstallTimeMillis(appContext)),
        database = createAppDatabase(appContext),
        reminderScheduler = WorkManagerDailyReminderScheduler(appContext),
        googleSignInClient = AndroidGoogleSignInClient(application, config.googleWebClientId),
        tokenStorage = KeystoreTokenStorage(appContext),
        httpClient = HttpClient(OkHttp) {
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 20_000
            }
        },
        apiBaseUrl = config.apiBaseUrl,
    )
}

/** Data da primeira instalação, mantida pelo Android entre atualizações do app. */
private fun firstInstallTimeMillis(context: Context): Long {
    val packageManager = context.packageManager
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(context.packageName, 0)
    }
    return info.firstInstallTime
}
