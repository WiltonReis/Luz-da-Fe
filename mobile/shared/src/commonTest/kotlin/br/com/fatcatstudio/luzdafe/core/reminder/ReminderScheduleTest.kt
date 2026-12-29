package br.com.fatcatstudio.luzdafe.core.reminder

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class ReminderScheduleTest {

    private val saoPaulo = TimeZone.of("America/Sao_Paulo")

    private fun at(text: String) = LocalDateTime.parse(text).toInstant(saoPaulo)

    @Test
    fun remindsLaterTodayWhenTheTimeHasNotPassed() {
        val delay = delayUntilNextReminder(now = at("2026-10-22T06:30:00"), time = LocalTime(7, 0), timeZone = saoPaulo)

        assertEquals(30.minutes, delay)
    }

    @Test
    fun remindsTomorrowWhenTheTimeHasPassed() {
        val delay = delayUntilNextReminder(now = at("2026-10-22T07:00:00"), time = LocalTime(7, 0), timeZone = saoPaulo)

        assertEquals(24.hours, delay)
    }

    @Test
    fun crossesMidnight() {
        val delay = delayUntilNextReminder(now = at("2026-10-22T23:00:00"), time = LocalTime(6, 0), timeZone = saoPaulo)

        assertEquals(7.hours, delay)
    }

    @Test
    fun convertsBetweenMinuteOfDayAndTime() {
        assertEquals(LocalTime(20, 30), reminderTimeFromMinuteOfDay(20 * 60 + 30))
        assertEquals(7 * 60, LocalTime(7, 0).minuteOfDay())
    }
}
