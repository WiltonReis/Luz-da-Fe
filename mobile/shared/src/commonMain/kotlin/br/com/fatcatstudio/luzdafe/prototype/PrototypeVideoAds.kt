package br.com.fatcatstudio.luzdafe.prototype

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.com.fatcatstudio.luzdafe.core.platform.AdShowResult
import br.com.fatcatstudio.luzdafe.core.platform.InterstitialAds
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.ad_label
import br.com.fatcatstudio.luzdafe.resources.ad_video_close
import br.com.fatcatstudio.luzdafe.resources.ad_video_close_in
import br.com.fatcatstudio.luzdafe.resources.ad_video_learn_more
import br.com.fatcatstudio.luzdafe.resources.ad_video_placeholder
import br.com.fatcatstudio.luzdafe.resources.ad_rewarded_countdown
import br.com.fatcatstudio.luzdafe.resources.ad_rewarded_earned
import br.com.fatcatstudio.luzdafe.resources.ad_rewarded_prototype
import br.com.fatcatstudio.luzdafe.resources.ad_video_prototype
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.stringResource
import kotlin.time.TimeSource

enum class PrototypeAdKind { INTERSTITIAL, REWARDED }

/**
 * Simula os anúncios em vídeo do AdMob (intersticial e premiado). No app real o SDK abre a própria
 * tela cheia; aqui a UI é desenhada por [PrototypeVideoAdOverlay].
 */
class PrototypeVideoAds {
    private val current = MutableStateFlow<PrototypeAdKind?>(null)
    val showing: StateFlow<PrototypeAdKind?> = current.asStateFlow()
    private var closed: CompletableDeferred<Boolean>? = null

    val interstitial: InterstitialAds = object : InterstitialAds {
        override suspend fun show(): AdShowResult {
            play(PrototypeAdKind.INTERSTITIAL)
            return AdShowResult.SHOWN
        }
    }

    val rewarded: RewardedAds = object : RewardedAds {
        override suspend fun show(): RewardedAdResult =
            if (play(PrototypeAdKind.REWARDED)) RewardedAdResult.REWARD_EARNED else RewardedAdResult.DISMISSED_EARLY
    }

    /** [watchedToEnd] = o vídeo chegou ao fim antes de fechar. */
    fun close(watchedToEnd: Boolean) {
        closed?.complete(watchedToEnd)
    }

    private suspend fun play(kind: PrototypeAdKind): Boolean {
        delay(250) // carregamento simulado
        val signal = CompletableDeferred<Boolean>().also { closed = it }
        current.value = kind
        try {
            return signal.await()
        } finally {
            current.value = null
            closed = null
        }
    }
}

private const val INTERSTITIAL_CLOSE_DELAY_SECONDS = 5
private const val INTERSTITIAL_VIDEO_SECONDS = 15
private const val REWARDED_VIDEO_SECONDS = 10

@Composable
fun PrototypeVideoAdOverlay(kind: PrototypeAdKind, onClose: (watchedToEnd: Boolean) -> Unit) {
    val rewarded = kind == PrototypeAdKind.REWARDED
    val videoSeconds = if (rewarded) REWARDED_VIDEO_SECONDS else INTERSTITIAL_VIDEO_SECONDS
    // Intersticial: "fechar" após alguns segundos. Premiado: fechar a qualquer momento, sem punição.
    val closeDelay = if (rewarded) 0 else INTERSTITIAL_CLOSE_DELAY_SECONDS
    var elapsedTenths by remember { mutableIntStateOf(0) }
    val progress = elapsedTenths / (videoSeconds * 10f)
    val finished = elapsedTenths >= videoSeconds * 10
    val secondsToClose = (closeDelay - elapsedTenths / 10).coerceAtLeast(0)

    // Mede tempo real (não conta "ticks"), para não atrasar em aparelhos lentos.
    LaunchedEffect(Unit) {
        val start = TimeSource.Monotonic.markNow()
        while (elapsedTenths < videoSeconds * 10) {
            delay(100)
            elapsedTenths = (start.elapsedNow().inWholeMilliseconds / 100).toInt().coerceAtMost(videoSeconds * 10)
        }
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF2C94C)) {
                        Text(
                            stringResource(Res.string.ad_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Box(Modifier.weight(1f))
                    if (rewarded) {
                        Text(
                            if (finished) {
                                stringResource(Res.string.ad_rewarded_earned)
                            } else {
                                stringResource(Res.string.ad_rewarded_countdown, videoSeconds - elapsedTenths / 10)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (finished) Color(0xFFF2C94C) else Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    }
                    if (secondsToClose > 0) {
                        Text(
                            stringResource(Res.string.ad_video_close_in, secondsToClose),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                    } else {
                        IconButton(
                            onClick = { onClose(finished) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                        ) {
                            Icon(Icons.Filled.Close, stringResource(Res.string.ad_video_close), tint = Color.White)
                        }
                    }
                }

                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 24.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF1F3B5C), Color(0xFF6B4E71), Color(0xFF8A6A1F))),
                            RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.25f)) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(16.dp).size(40.dp),
                            )
                        }
                        Text(
                            stringResource(Res.string.ad_video_placeholder),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = Color(0xFFF2C94C),
                    trackColor = Color.White.copy(alpha = 0.2f),
                )
                Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(if (rewarded) Res.string.ad_rewarded_prototype else Res.string.ad_video_prototype),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.6f),
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f),
                    )
                    FilledTonalButton(onClick = {}) { Text(stringResource(Res.string.ad_video_learn_more)) }
                }
            }
        }
    }
}
