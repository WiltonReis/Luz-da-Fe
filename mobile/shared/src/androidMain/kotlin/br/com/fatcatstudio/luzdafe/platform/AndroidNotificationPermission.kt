package br.com.fatcatstudio.luzdafe.platform

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import br.com.fatcatstudio.luzdafe.core.platform.NotificationPermission
import kotlinx.coroutines.CompletableDeferred

/** Criar em `Activity.onCreate` (o pedido de permissão precisa ser registrado antes de a tela iniciar). */
class AndroidNotificationPermission(private val activity: ComponentActivity) : NotificationPermission {

    private var pending: CompletableDeferred<Boolean>? = null

    private val launcher = activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        pending?.complete(granted)
        pending = null
    }

    override fun isGranted(): Boolean {
        val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return permitted && activity.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
    }

    override suspend fun request(): Boolean {
        if (isGranted()) return true
        // Antes do Android 13 não há pedido: as notificações foram desligadas nas configurações.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val result = CompletableDeferred<Boolean>().also { pending = it }
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        return result.await() && isGranted()
    }

    override fun openSystemSettings() {
        activity.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName),
        )
    }
}
