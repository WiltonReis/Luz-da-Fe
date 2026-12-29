package br.com.fatcatstudio.luzdafe.platform

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import br.com.fatcatstudio.luzdafe.app.AppContainer
import kotlin.time.Instant

fun createAndroidAppContainer(context: Context): AppContainer {
    val appContext = context.applicationContext
    return AppContainer(
        shareLauncher = AndroidShareLauncher(appContext),
        applicationId = appContext.packageName,
        installedAt = Instant.fromEpochMilliseconds(firstInstallTimeMillis(appContext)),
        database = createAppDatabase(appContext),
        reminderScheduler = WorkManagerDailyReminderScheduler(appContext),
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
