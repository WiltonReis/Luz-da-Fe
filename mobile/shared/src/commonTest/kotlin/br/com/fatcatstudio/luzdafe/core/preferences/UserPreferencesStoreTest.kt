package br.com.fatcatstudio.luzdafe.core.preferences

import br.com.fatcatstudio.luzdafe.core.platform.DailyReminderScheduler
import br.com.fatcatstudio.luzdafe.core.reminder.ReminderSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class UserPreferencesStoreTest {

    private class FakeScheduler : DailyReminderScheduler {
        val calls = mutableListOf<String>()
        override fun schedule(time: LocalTime) { calls += "schedule $time" }
        override fun cancel() { calls += "cancel" }
    }

    private val scheduler = FakeScheduler()
    private val storage = InMemoryUserPreferencesStorage()

    private fun TestScope.store() = UserPreferencesStore(storage, scheduler, backgroundScope)

    @Test
    fun isLoadingUntilStorageAnswers() = runTest {
        val store = store()
        assertNull(store.preferences.value)

        runCurrent()

        assertEquals(UserPreferences(), store.preferences.value)
    }

    @Test
    fun firstOpenShowsOnboardingWithReminderOff() = runTest {
        val store = store()
        runCurrent()

        val prefs = store.preferences.value!!
        assertFalse(prefs.onboardingCompleted)
        assertFalse(prefs.reminder.enabled)
        assertEquals(listOf("cancel"), scheduler.calls)
    }

    @Test
    fun completingOnboardingWithReminderSchedulesIt() = runTest {
        val store = store()
        runCurrent()

        store.completeOnboarding(reminderEnabled = true, time = LocalTime(6, 0))
        runCurrent()

        assertTrue(store.preferences.value!!.onboardingCompleted)
        assertEquals(ReminderSettings(enabled = true, time = LocalTime(6, 0)), store.preferences.value!!.reminder)
        assertEquals("schedule 06:00", scheduler.calls.last())
        assertTrue(storage.saved.onboardingCompleted)
    }

    @Test
    fun skippingTheReminderStillFinishesOnboarding() = runTest {
        val store = store()
        runCurrent()

        store.completeOnboarding(reminderEnabled = false, time = LocalTime(7, 0))
        runCurrent()

        assertTrue(store.preferences.value!!.onboardingCompleted)
        assertFalse(store.preferences.value!!.reminder.enabled)
        assertEquals(listOf("cancel"), scheduler.calls)
    }

    @Test
    fun changingTimeReschedulesAndTurningOffCancels() = runTest {
        val store = store()
        runCurrent()
        store.completeOnboarding(reminderEnabled = true, time = LocalTime(7, 0))
        runCurrent()

        store.setReminderTime(LocalTime(20, 0))
        runCurrent()
        assertEquals("schedule 20:00", scheduler.calls.last())

        store.setReminderEnabled(false)
        runCurrent()
        assertEquals("cancel", scheduler.calls.last())
        assertEquals(LocalTime(20, 0), store.preferences.value!!.reminder.time)
    }

    @Test
    fun reschedulesOnAppStartSoTheNextReminderIsRecomputed() = runTest {
        storage.saved = UserPreferences(onboardingCompleted = true, reminder = ReminderSettings(enabled = true, time = LocalTime(12, 0)))

        store()
        runCurrent()

        assertEquals(listOf("schedule 12:00"), scheduler.calls)
    }

    @Test
    fun quickSuccessiveChangesAreAllApplied() = runTest {
        val store = store()
        runCurrent()

        store.completeOnboarding(reminderEnabled = true, time = LocalTime(7, 0))
        store.setReminderTime(LocalTime(6, 0))
        store.setReminderEnabled(false)
        runCurrent()

        assertEquals(
            UserPreferences(onboardingCompleted = true, reminder = ReminderSettings(enabled = false, time = LocalTime(6, 0))),
            storage.saved,
        )
    }
}
