package br.com.fatcatstudio.luzdafe.core.preferences.local

import br.com.fatcatstudio.luzdafe.core.preferences.UserPreferences
import br.com.fatcatstudio.luzdafe.core.preferences.UserPreferencesStorage
import br.com.fatcatstudio.luzdafe.core.reminder.ReminderSettings
import br.com.fatcatstudio.luzdafe.core.reminder.minuteOfDay
import br.com.fatcatstudio.luzdafe.core.reminder.reminderTimeFromMinuteOfDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalUserPreferencesStorage(private val dao: UserPreferencesDao) : UserPreferencesStorage {

    override val preferences: Flow<UserPreferences> = dao.observe().map { it?.toModel() ?: UserPreferences() }

    override suspend fun save(preferences: UserPreferences) {
        dao.upsert(
            UserPreferencesEntity(
                onboardingCompleted = preferences.onboardingCompleted,
                reminderEnabled = preferences.reminder.enabled,
                reminderMinuteOfDay = preferences.reminder.time.minuteOfDay(),
            ),
        )
    }

    private fun UserPreferencesEntity.toModel() = UserPreferences(
        onboardingCompleted = onboardingCompleted,
        reminder = ReminderSettings(enabled = reminderEnabled, time = reminderTimeFromMinuteOfDay(reminderMinuteOfDay)),
    )
}
