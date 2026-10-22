package com.palavradodia.core.designsystem

import androidx.compose.runtime.Composable
import com.palavradodia.feature.prayer.domain.PrayerCategory
import com.palavradodia.resources.Res
import com.palavradodia.resources.date_format
import com.palavradodia.resources.months
import com.palavradodia.resources.prayer_category_afternoon
import com.palavradodia.resources.prayer_category_family
import com.palavradodia.resources.prayer_category_gratitude
import com.palavradodia.resources.prayer_category_healing
import com.palavradodia.resources.prayer_category_meal
import com.palavradodia.resources.prayer_category_morning
import com.palavradodia.resources.prayer_category_night
import com.palavradodia.resources.prayer_category_peace
import com.palavradodia.resources.prayer_category_protection
import com.palavradodia.resources.weekdays
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/** "terça-feira, 21 de outubro" */
@Composable
fun formatLongDate(date: LocalDate): String {
    val weekdays = stringArrayResource(Res.array.weekdays)
    val months = stringArrayResource(Res.array.months)
    return stringResource(
        Res.string.date_format,
        weekdays[date.dayOfWeek.ordinal],
        date.day,
        months[date.month.ordinal],
    )
}

fun formatTime(time: LocalTime): String =
    "${time.hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')}"

fun PrayerCategory.label(): StringResource = when (this) {
    PrayerCategory.MORNING -> Res.string.prayer_category_morning
    PrayerCategory.AFTERNOON -> Res.string.prayer_category_afternoon
    PrayerCategory.NIGHT -> Res.string.prayer_category_night
    PrayerCategory.MEAL -> Res.string.prayer_category_meal
    PrayerCategory.GRATITUDE -> Res.string.prayer_category_gratitude
    PrayerCategory.PROTECTION -> Res.string.prayer_category_protection
    PrayerCategory.FAMILY -> Res.string.prayer_category_family
    PrayerCategory.HEALING -> Res.string.prayer_category_healing
    PrayerCategory.PEACE -> Res.string.prayer_category_peace
}

/** "1:05" */
fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    return "${totalSeconds / 60}:${(totalSeconds % 60).toString().padStart(2, '0')}"
}

/** "1,25" (vírgula decimal pt-BR). */
fun formatSpeed(speed: Float): String = when (speed) {
    1f -> "1"
    else -> speed.toString().trimEnd('0').trimEnd('.').replace('.', ',')
}
