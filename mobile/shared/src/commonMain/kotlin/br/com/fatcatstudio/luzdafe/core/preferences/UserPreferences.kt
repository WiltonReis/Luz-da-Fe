package br.com.fatcatstudio.luzdafe.core.preferences

import br.com.fatcatstudio.luzdafe.core.reminder.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Preferências deste aparelho (não sincronizadas). */
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val reminder: ReminderSettings = ReminderSettings(),
)

/** Onde as preferências ficam gravadas (Room no app; memória nos testes). */
interface UserPreferencesStorage {
    /** Emite [UserPreferences] padrão enquanto nada foi gravado. */
    val preferences: Flow<UserPreferences>
    suspend fun save(preferences: UserPreferences)
}

class InMemoryUserPreferencesStorage(initial: UserPreferences = UserPreferences()) : UserPreferencesStorage {
    private val state = MutableStateFlow(initial)
    var saved: UserPreferences
        get() = state.value
        set(value) { state.value = value }

    override val preferences: Flow<UserPreferences> = state

    override suspend fun save(preferences: UserPreferences) {
        state.value = preferences
    }
}
