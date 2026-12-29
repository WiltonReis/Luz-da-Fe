package br.com.fatcatstudio.luzdafe.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.fatcatstudio.luzdafe.core.ads.UnlockProblem
import br.com.fatcatstudio.luzdafe.core.narration.NarrationAccess
import br.com.fatcatstudio.luzdafe.core.narration.NarrationState
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.listen_pause
import br.com.fatcatstudio.luzdafe.resources.listen_play
import br.com.fatcatstudio.luzdafe.resources.listen_speed_button
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_premium_only
import br.com.fatcatstudio.luzdafe.resources.prayer_listen_with_ad
import br.com.fatcatstudio.luzdafe.resources.unlock_not_now
import br.com.fatcatstudio.luzdafe.resources.unlock_problem_no_ad
import br.com.fatcatstudio.luzdafe.resources.unlock_problem_not_completed
import br.com.fatcatstudio.luzdafe.resources.unlock_see_plans
import br.com.fatcatstudio.luzdafe.resources.unlock_watch
import org.jetbrains.compose.resources.stringResource

/**
 * Oferta de anúncio premiado (opt-in explícito, recompensa descrita — política AdMob).
 * Usada para abrir Palavras do Dia antigas e para ouvir orações no plano gratuito.
 */
@Composable
fun RewardedAdOfferDialog(
    title: String,
    body: String,
    premiumHint: String,
    isWatchingAd: Boolean,
    problem: UnlockProblem?,
    onWatchAd: () -> Unit,
    onSeePlans: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(body)
                if (problem != null) {
                    Text(
                        stringResource(
                            when (problem) {
                                UnlockProblem.AD_NOT_COMPLETED -> Res.string.unlock_problem_not_completed
                                UnlockProblem.NO_AD_AVAILABLE -> Res.string.unlock_problem_no_ad
                            },
                        ),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(premiumHint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Button(onClick = onWatchAd, enabled = !isWatchingAd) {
                if (isWatchingAd) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(Res.string.unlock_watch))
                }
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onSeePlans) { Text(stringResource(Res.string.unlock_see_plans)) }
                TextButton(onClick = onDismiss) { Text(stringResource(Res.string.unlock_not_now)) }
            }
        },
    )
}

/** Barra compacta de narração (orações). Cadeado só quando nem anúncio libera. */
@Composable
fun NarrationPlayerBar(
    title: String,
    state: NarrationState,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onPremiumRequired: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(20.dp), color = colors.primaryContainer, modifier = modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val description = stringResource(if (state.isPlaying) Res.string.listen_pause else Res.string.listen_play)
            FilledIconButton(
                onClick = if (state.access == NarrationAccess.PREMIUM_REQUIRED) onPremiumRequired else onTogglePlay,
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.primary),
            ) {
                when {
                    state.access == NarrationAccess.PREMIUM_REQUIRED -> Icon(Icons.Filled.Lock, description, tint = colors.onPrimary)
                    state.isPlaying -> PauseIcon(colors.onPrimary, barHeight = 18.dp)
                    else -> Icon(Icons.Filled.PlayArrow, description, tint = colors.onPrimary, modifier = Modifier.size(30.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = colors.onPrimaryContainer)
                when (state.access) {
                    NarrationAccess.AD_REQUIRED -> Text(
                        stringResource(Res.string.prayer_listen_with_ad),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    )
                    NarrationAccess.PREMIUM_REQUIRED -> Text(
                        stringResource(Res.string.prayer_listen_premium_only),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    )
                    else -> {
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = colors.secondary,
                            trackColor = colors.surface,
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                        )
                        Text(
                            "${formatDuration(state.positionMillis)} / ${formatDuration(state.durationMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                        )
                    }
                }
            }
            if (state.canPlay) {
                val speedDescription = stringResource(Res.string.listen_speed_button)
                TextButton(onClick = onCycleSpeed, modifier = Modifier.semantics { contentDescription = speedDescription }) {
                    Text("${formatSpeed(state.speed)}×")
                }
            }
        }
    }
}

/** Ícone de pausa (o conjunto core de ícones não tem "Pause"). */
@Composable
fun PauseIcon(color: Color, barHeight: androidx.compose.ui.unit.Dp = 28.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(barHeight / 3.5f)) {
        repeat(2) {
            Box(Modifier.width(barHeight / 3.5f).height(barHeight).background(color, RoundedCornerShape(2.dp)))
        }
    }
}
