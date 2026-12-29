package br.com.fatcatstudio.luzdafe.platform

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import br.com.fatcatstudio.luzdafe.core.platform.DailyReminderScheduler
import br.com.fatcatstudio.luzdafe.core.reminder.delayUntilNextReminder
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.reminder_channel_description
import br.com.fatcatstudio.luzdafe.resources.reminder_channel_name
import br.com.fatcatstudio.luzdafe.resources.reminder_notification_body
import br.com.fatcatstudio.luzdafe.resources.reminder_notification_title
import br.com.fatcatstudio.luzdafe.shared.R
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.getString
import java.util.concurrent.TimeUnit
import kotlin.time.Clock

/**
 * Lembrete diário com WorkManager (D-009): trabalho periódico de 24 h cujo primeiro disparo cai no
 * horário escolhido. O WorkManager mantém o agendamento após reiniciar o aparelho. Como o app
 * reagenda a cada abertura, eventuais atrasos do Android (modo soneca) não se acumulam.
 */
class WorkManagerDailyReminderScheduler(
    private val context: Context,
    private val clock: Clock = Clock.System,
) : DailyReminderScheduler {

    override fun schedule(time: LocalTime) {
        val delay = delayUntilNextReminder(clock.now(), time, TimeZone.currentSystemDefault())
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay.inWholeMilliseconds, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, request)
    }

    override fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "daily-reminder"
    }
}

class DailyReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        showDailyReminderNotification(applicationContext)
        return Result.success()
    }
}

private const val CHANNEL_ID = "daily_reminder"
private const val NOTIFICATION_ID = 1

/** Texto genérico: nenhum conteúdo do usuário vai para a notificação (aparece na tela bloqueada). */
private suspend fun showDailyReminderNotification(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java)
    val permitted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    if (!permitted || !manager.areNotificationsEnabled()) return

    manager.createNotificationChannel(
        NotificationChannel(CHANNEL_ID, getString(Res.string.reminder_channel_name), NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = getString(Res.string.reminder_channel_description)
        },
    )
    val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val contentIntent = openApp?.let {
        PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
    val notification = Notification.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(getString(Res.string.reminder_notification_title))
        .setContentText(getString(Res.string.reminder_notification_body))
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .build()
    manager.notify(NOTIFICATION_ID, notification)
}
