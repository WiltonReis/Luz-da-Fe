package com.palavradodia.core.reminder

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalTime

data class ReminderSettings(
    val enabled: Boolean = true,
    val time: LocalTime = LocalTime(7, 0),
)

/** Protótipo: só guarda a preferência. Real: DataStore + DailyReminderScheduler (WorkManager) — D-009. */
class ReminderSettingsStore {
    private val state = MutableStateFlow(ReminderSettings())
    val settings: StateFlow<ReminderSettings> = state.asStateFlow()

    fun setEnabled(enabled: Boolean) = state.update { it.copy(enabled = enabled) }

    fun setTime(time: LocalTime) = state.update { it.copy(time = time) }
}
