package br.com.fatcatstudio.luzdafe.core.preferences

import br.com.fatcatstudio.luzdafe.core.platform.DailyReminderScheduler
import br.com.fatcatstudio.luzdafe.core.reminder.ReminderSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.LocalTime

/**
 * Preferências do aparelho + agendamento do lembrete diário, que sempre segue o que está gravado:
 * ligado → agenda no horário escolhido (também a cada abertura do app, recalculando o próximo);
 * desligado → cancela. Quem pede a permissão de notificação é a UI, antes de ligar.
 */
class UserPreferencesStore(
    private val storage: UserPreferencesStorage,
    private val scheduler: DailyReminderScheduler,
    private val scope: CoroutineScope,
) {
    /** `null` enquanto carrega do disco (o app ainda não sabe se mostra o onboarding). */
    val preferences: StateFlow<UserPreferences?> = storage.preferences.stateIn(scope, SharingStarted.Eagerly, null)

    private val writeLock = Mutex()

    init {
        scope.launch {
            storage.preferences.map { it.reminder }.distinctUntilChanged().collect { reminder ->
                if (reminder.enabled) scheduler.schedule(reminder.time) else scheduler.cancel()
            }
        }
    }

    fun completeOnboarding(reminderEnabled: Boolean, time: LocalTime) = update {
        it.copy(onboardingCompleted = true, reminder = ReminderSettings(enabled = reminderEnabled, time = time))
    }

    fun setReminderEnabled(enabled: Boolean) = update { it.copy(reminder = it.reminder.copy(enabled = enabled)) }

    fun setReminderTime(time: LocalTime) = update { it.copy(reminder = it.reminder.copy(time = time)) }

    private fun update(change: (UserPreferences) -> UserPreferences) {
        scope.launch {
            writeLock.withLock { storage.save(change(storage.preferences.first())) }
        }
    }
}
