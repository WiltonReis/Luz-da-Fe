package br.com.fatcatstudio.luzdafe.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.core.designsystem.CalendarMonth
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWordAccess
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.calendar_go_today
import br.com.fatcatstudio.luzdafe.resources.calendar_locked_day
import br.com.fatcatstudio.luzdafe.resources.calendar_month_year
import br.com.fatcatstudio.luzdafe.resources.calendar_next_month
import br.com.fatcatstudio.luzdafe.resources.calendar_premium_hint
import br.com.fatcatstudio.luzdafe.resources.calendar_previous_month
import br.com.fatcatstudio.luzdafe.resources.calendar_see_plans
import br.com.fatcatstudio.luzdafe.resources.calendar_title
import br.com.fatcatstudio.luzdafe.resources.months
import br.com.fatcatstudio.luzdafe.resources.weekday_initials_sunday_first
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

/**
 * Calendário para escolher a Palavra do Dia. Cada dia é desenhado conforme [accessOf]:
 * disponível, bloqueado (cadeado → oferta de anúncio premiado ou Premium) ou indisponível (futuro / antes do acervo).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyWordCalendarSheet(
    selectedDate: LocalDate,
    today: LocalDate,
    archiveStart: LocalDate,
    isPremium: Boolean,
    accessOf: (LocalDate) -> DailyWordAccess,
    onSelect: (LocalDate) -> Unit,
    onOpenPlans: () -> Unit,
    onDismiss: () -> Unit,
) {
    var month by remember { mutableStateOf(CalendarMonth.containing(selectedDate)) }
    val firstMonth = CalendarMonth.containing(archiveStart)
    val lastMonth = CalendarMonth.containing(today)
    val monthNames = stringArrayResource(Res.array.months)
    val weekdayInitials = stringArrayResource(Res.array.weekday_initials_sunday_first)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(stringResource(Res.string.calendar_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { month = month.previous() }, enabled = month.firstDay > firstMonth.firstDay) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(Res.string.calendar_previous_month))
                }
                Text(
                    stringResource(
                        Res.string.calendar_month_year,
                        monthNames[month.firstDay.month.ordinal],
                        month.firstDay.year,
                    ).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { month = month.next() }, enabled = month.firstDay < lastMonth.firstDay) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(Res.string.calendar_next_month))
                }
            }

            Row(Modifier.padding(vertical = 8.dp)) {
                weekdayInitials.forEach { initial ->
                    Text(
                        initial,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            month.cells.chunked(7).forEach { week ->
                Row {
                    week.forEach { date ->
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp)) {
                            if (date != null) {
                                DayCell(
                                    date = date,
                                    access = accessOf(date),
                                    isSelected = date == selectedDate,
                                    isToday = date == today,
                                    onSelect = { onSelect(date) },
                                )
                            }
                        }
                    }
                }
            }

            if (!isPremium) {
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Row(
                        Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            stringResource(Res.string.calendar_premium_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onOpenPlans) { Text(stringResource(Res.string.calendar_see_plans)) }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { onSelect(today) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.calendar_go_today))
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    access: DailyWordAccess,
    isSelected: Boolean,
    isToday: Boolean,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val lockedDescription = stringResource(Res.string.calendar_locked_day, date.day)
    val background = if (isSelected) colors.primary else colors.surface
    val textColor = when {
        isSelected -> colors.onPrimary
        access == DailyWordAccess.AVAILABLE -> colors.onSurface
        access == DailyWordAccess.LOCKED -> colors.onSurfaceVariant.copy(alpha = 0.7f)
        else -> colors.outline.copy(alpha = 0.4f)
    }

    var modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape).background(background)
    if (isToday && !isSelected) modifier = modifier.border(1.5.dp, colors.primary, CircleShape)
    modifier = when (access) {
        DailyWordAccess.AVAILABLE -> modifier.clickable(onClick = onSelect)
        DailyWordAccess.LOCKED -> modifier.clickable(onClick = onSelect).semantics { contentDescription = lockedDescription }
        DailyWordAccess.UNAVAILABLE -> modifier
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                date.day.toString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
            )
            if (access == DailyWordAccess.LOCKED) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = colors.secondary,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
