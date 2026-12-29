package br.com.fatcatstudio.luzdafe.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.dialog_cancel
import br.com.fatcatstudio.luzdafe.resources.dialog_confirm
import br.com.fatcatstudio.luzdafe.resources.reminder_time_other
import br.com.fatcatstudio.luzdafe.resources.reminder_time_picker_title
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource

private val SuggestedReminderTimes = listOf(LocalTime(6, 0), LocalTime(7, 0), LocalTime(12, 0), LocalTime(20, 0))

/** Horários sugeridos + "Outro horário" (relógio). Um horário escolhido no relógio aparece no último chip. */
@Composable
fun ReminderTimeSelector(selected: LocalTime, onSelect: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    var picking by remember { mutableStateOf(false) }
    val isCustom = selected !in SuggestedReminderTimes

    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SuggestedReminderTimes.forEach { time ->
            FilterChip(selected = selected == time, onClick = { onSelect(time) }, label = { Text(formatTime(time)) })
        }
        FilterChip(
            selected = isCustom,
            onClick = { picking = true },
            label = { Text(if (isCustom) formatTime(selected) else stringResource(Res.string.reminder_time_other)) },
        )
    }

    if (picking) {
        ReminderTimePickerDialog(
            initial = selected,
            onConfirm = {
                picking = false
                onSelect(it)
            },
            onDismiss = { picking = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(initial: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.reminder_time_picker_title)) },
        text = { TimePicker(state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime(state.hour, state.minute)) }) { Text(stringResource(Res.string.dialog_confirm)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.dialog_cancel)) } },
    )
}
