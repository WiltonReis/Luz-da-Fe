package br.com.fatcatstudio.luzdafe.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.core.designsystem.CrossIcon
import br.com.fatcatstudio.luzdafe.core.designsystem.PlaylistAddIcon
import br.com.fatcatstudio.luzdafe.core.designsystem.ReminderTimeSelector
import br.com.fatcatstudio.luzdafe.core.designsystem.SectionCard
import br.com.fatcatstudio.luzdafe.core.platform.NotificationPermission
import br.com.fatcatstudio.luzdafe.core.preferences.UserPreferencesStore
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.onboarding_enable_reminder
import br.com.fatcatstudio.luzdafe.resources.onboarding_point_daily_word
import br.com.fatcatstudio.luzdafe.resources.onboarding_point_playlists
import br.com.fatcatstudio.luzdafe.resources.onboarding_point_prayers
import br.com.fatcatstudio.luzdafe.resources.onboarding_reminder_body
import br.com.fatcatstudio.luzdafe.resources.onboarding_reminder_title
import br.com.fatcatstudio.luzdafe.resources.onboarding_skip_reminder
import br.com.fatcatstudio.luzdafe.resources.onboarding_subtitle
import br.com.fatcatstudio.luzdafe.resources.onboarding_title
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Primeira abertura: apresenta o app e oferece o lembrete diário. Só pede a permissão de
 * notificação se a pessoa escolher o lembrete; negar não impede de usar o app.
 */
@Composable
fun OnboardingRoute(preferencesStore: UserPreferencesStore, notificationPermission: NotificationPermission) {
    val scope = rememberCoroutineScope()
    var time by remember { mutableStateOf(LocalTime(7, 0)) }
    var requesting by remember { mutableStateOf(false) }

    OnboardingScreen(
        time = time,
        onTimeChange = { time = it },
        requesting = requesting,
        onEnableReminder = {
            requesting = true
            scope.launch {
                val granted = notificationPermission.request()
                preferencesStore.completeOnboarding(reminderEnabled = granted, time = time)
            }
        },
        onSkip = { preferencesStore.completeOnboarding(reminderEnabled = false, time = time) },
    )
}

@Composable
fun OnboardingScreen(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    requesting: Boolean,
    onEnableReminder: () -> Unit,
    onSkip: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxSize(), color = colors.background) {
        Column(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                Modifier
                    .size(88.dp)
                    .background(Brush.linearGradient(listOf(colors.primary, Color(0xFF4B3F6B), colors.secondary)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CrossIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(Res.string.onboarding_title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(
                    stringResource(Res.string.onboarding_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Highlight(Icons.Filled.DateRange, Res.string.onboarding_point_daily_word)
                Highlight(Icons.AutoMirrored.Filled.List, Res.string.onboarding_point_prayers)
                Highlight(PlaylistAddIcon, Res.string.onboarding_point_playlists)
            }
            SectionCard {
                Text(stringResource(Res.string.onboarding_reminder_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(Res.string.onboarding_reminder_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                ReminderTimeSelector(selected = time, onSelect = onTimeChange)
            }
            Spacer(Modifier.height(4.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Button(onClick = onEnableReminder, enabled = !requesting, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.onboarding_enable_reminder))
                }
                TextButton(onClick = onSkip, enabled = !requesting) {
                    Text(stringResource(Res.string.onboarding_skip_reminder))
                }
            }
        }
    }
}

@Composable
private fun Highlight(icon: ImageVector, text: StringResource) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp))
        Text(stringResource(text), style = MaterialTheme.typography.bodyLarge)
    }
}
