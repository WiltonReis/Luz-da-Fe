package com.palavradodia.core.preferences.local

import com.palavradodia.core.preferences.UserPreferences
import com.palavradodia.core.preferences.UserPreferencesStorage
import com.palavradodia.core.reminder.ReminderSettings
import com.palavradodia.core.reminder.minuteOfDay
import com.palavradodia.core.reminder.reminderTimeFromMinuteOfDay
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
