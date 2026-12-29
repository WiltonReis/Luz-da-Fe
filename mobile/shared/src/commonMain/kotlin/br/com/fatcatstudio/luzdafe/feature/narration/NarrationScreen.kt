package br.com.fatcatstudio.luzdafe.feature.narration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.core.designsystem.LoadingBox
import br.com.fatcatstudio.luzdafe.core.designsystem.PauseIcon
import br.com.fatcatstudio.luzdafe.core.designsystem.formatDuration
import br.com.fatcatstudio.luzdafe.core.designsystem.formatSpeed
import br.com.fatcatstudio.luzdafe.core.designsystem.ShareButton
import br.com.fatcatstudio.luzdafe.core.designsystem.formatLongDate
import br.com.fatcatstudio.luzdafe.core.share.ShareCopy
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.listen_heading
import br.com.fatcatstudio.luzdafe.resources.listen_locked_body
import br.com.fatcatstudio.luzdafe.resources.listen_locked_title
import br.com.fatcatstudio.luzdafe.resources.listen_pause
import br.com.fatcatstudio.luzdafe.resources.listen_play
import br.com.fatcatstudio.luzdafe.resources.listen_see_plans
import br.com.fatcatstudio.luzdafe.resources.listen_speed
import br.com.fatcatstudio.luzdafe.resources.share_download
import br.com.fatcatstudio.luzdafe.resources.share_invite
import org.jetbrains.compose.resources.stringResource

@Composable
fun NarrationRoute(container: AppContainer, onOpenPlans: () -> Unit) {
    val viewModel = viewModel {
        NarrationViewModel(container.dailyWordRepository, container.entitlementStore, container.today)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val copy = ShareCopy(stringResource(Res.string.share_invite), stringResource(Res.string.share_download))
    NarrationScreen(
        state = state,
        onTogglePlay = viewModel::togglePlay,
        onCycleSpeed = viewModel::cycleSpeed,
        onShare = {
            state.dailyWord?.let { container.shareLauncher.shareText(container.shareTextBuilder.forDailyWord(it, copy)) }
        },
        onOpenPlans = onOpenPlans,
    )
}

@Composable
fun NarrationScreen(
    state: NarrationUiState,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onShare: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(colors.primaryContainer, colors.background, colors.background)))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(stringResource(Res.string.listen_heading), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)

        val word = state.dailyWord
        if (word == null) {
            LoadingBox()
            return@Column
        }
        Text(formatLongDate(word.date), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)

        Cover(title = word.title, reference = "${word.passage.reference.label} (${word.passage.translationCode})")

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = colors.secondary,
                trackColor = colors.outlineVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
            Row {
                Text(formatDuration(state.positionMillis), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text(formatDuration(state.durationMillis), style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            val speedDescription = stringResource(Res.string.listen_speed, "${formatSpeed(state.speed)}×")
            OutlinedButton(
                onClick = onCycleSpeed,
                enabled = !state.isLocked,
                modifier = Modifier.semantics { contentDescription = speedDescription },
            ) {
                Text("${formatSpeed(state.speed)}×", style = MaterialTheme.typography.labelLarge)
            }
            val playDescription = stringResource(if (state.isPlaying) Res.string.listen_pause else Res.string.listen_play)
            FilledIconButton(
                onClick = if (state.isLocked) onOpenPlans else onTogglePlay,
                modifier = Modifier.size(80.dp).shadow(8.dp, CircleShape),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = colors.primary),
            ) {
                when {
                    state.isLocked -> Icon(Icons.Filled.Lock, playDescription, tint = colors.onPrimary, modifier = Modifier.size(32.dp))
                    state.isPlaying -> PauseIcon(colors.onPrimary)
                    else -> Icon(Icons.Filled.PlayArrow, playDescription, tint = colors.onPrimary, modifier = Modifier.size(44.dp))
                }
            }
            ShareButton(onShare)
        }

        if (state.isLocked) {
            Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.listen_locked_title), style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        stringResource(Res.string.listen_locked_body),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = colors.onSurfaceVariant,
                    )
                    Button(onClick = onOpenPlans, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(Res.string.listen_see_plans))
                    }
                }
            }
        }

    }
}

@Composable
private fun Cover(title: String, reference: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth(0.82f)
            .aspectRatio(1f)
            .shadow(16.dp, RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(listOf(colors.primary, Color(0xFF4B3F6B), colors.secondary)),
                RoundedCornerShape(32.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "“",
            fontFamily = FontFamily.Serif,
            fontSize = 160.sp,
            color = Color.White.copy(alpha = 0.12f),
            modifier = Modifier.align(Alignment.TopStart).padding(start = 20.dp),
        )
        Column(
            Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Text(reference, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
        }
    }
}
