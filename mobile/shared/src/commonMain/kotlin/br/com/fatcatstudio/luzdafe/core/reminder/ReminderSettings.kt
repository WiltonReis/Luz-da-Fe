package br.com.fatcatstudio.luzdafe.core.reminder

import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Instant

/** Lembrete diário local da Palavra do Dia (D-009). Desligado até o usuário escolher no onboarding. */
data class ReminderSettings(
    val enabled: Boolean = false,
    val time: LocalTime = LocalTime(7, 0),
)

/** Quanto falta para o próximo lembrete: hoje, se o horário ainda não chegou; senão, amanhã. */
fun delayUntilNextReminder(now: Instant, time: LocalTime, timeZone: TimeZone): Duration {
    val today = now.toLocalDateTime(timeZone).date
    val todayAt = today.atTime(time).toInstant(timeZone)
    val next = if (todayAt > now) todayAt else today.plus(DatePeriod(days = 1)).atTime(time).toInstant(timeZone)
    return next - now
}

fun LocalTime.minuteOfDay(): Int = hour * 60 + minute

fun reminderTimeFromMinuteOfDay(minuteOfDay: Int): LocalTime = LocalTime(minuteOfDay / 60, minuteOfDay % 60)
