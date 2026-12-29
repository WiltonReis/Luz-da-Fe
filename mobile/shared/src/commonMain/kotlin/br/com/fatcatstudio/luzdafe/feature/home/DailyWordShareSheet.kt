package br.com.fatcatstudio.luzdafe.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fatcatstudio.luzdafe.core.designsystem.CrossIcon
import br.com.fatcatstudio.luzdafe.core.designsystem.formatLongDate
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import br.com.fatcatstudio.luzdafe.resources.Res
import br.com.fatcatstudio.luzdafe.resources.app_name
import br.com.fatcatstudio.luzdafe.resources.daily_word_label
import br.com.fatcatstudio.luzdafe.resources.share_as_image
import br.com.fatcatstudio.luzdafe.resources.share_as_text
import br.com.fatcatstudio.luzdafe.resources.share_card_cta
import br.com.fatcatstudio.luzdafe.resources.share_sheet_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** A imagem exportada tem sempre este tamanho (4:5, bom para WhatsApp, Instagram e Status). */
private const val CARD_WIDTH_PX = 1080
private const val CARD_HEIGHT_PX = 1350

/** O card é desenhado num espaço fixo de 360 × 450 dp → 3 px por dp, em qualquer celular. */
private val CardDensity = Density(density = CARD_WIDTH_PX / 360f, fontScale = 1f)

private val Gold = Color(0xFFE3C46F)

/** Versículos longos ganham letra menor para caber no card sem cortar. */
internal fun shareCardVerseFontSize(length: Int): Int = when {
    length <= 110 -> 25
    length <= 200 -> 21
    length <= 320 -> 18
    else -> 15
}

/** Prévia do card + "Compartilhar imagem" (com legenda e link) ou "Enviar só o texto". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyWordShareSheet(
    dailyWord: DailyWord,
    onShareImage: suspend (ImageBitmap) -> Unit,
    onShareText: () -> Unit,
    onDismiss: () -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    var exporting by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(Res.string.share_sheet_title), style = MaterialTheme.typography.titleLarge)
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Prévia de até 300 dp de largura, para os botões caberem abaixo dela.
                val previewWidthPx = minOf(constraints.maxWidth.toFloat(), with(LocalDensity.current) { 300.dp.toPx() })
                val scale = previewWidthPx / CARD_WIDTH_PX
                Box(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        // Mede o card em 1080 × 1350 px e o mostra reduzido.
                        .layout { measurable, _ ->
                            val placeable = measurable.measure(Constraints.fixed(CARD_WIDTH_PX, CARD_HEIGHT_PX))
                            layout((CARD_WIDTH_PX * scale).roundToInt(), (CARD_HEIGHT_PX * scale).roundToInt()) {
                                placeable.placeWithLayer(0, 0) {
                                    scaleX = scale
                                    scaleY = scale
                                    transformOrigin = TransformOrigin(0f, 0f)
                                }
                            }
                        }
                        // Grava o desenho em tamanho real: é dele que sai a imagem compartilhada.
                        .drawWithContent {
                            layer.record { this@drawWithContent.drawContent() }
                            drawLayer(layer)
                        },
                ) {
                    CompositionLocalProvider(LocalDensity provides CardDensity) {
                        DailyWordShareCard(dailyWord)
                    }
                }
            }
            Button(
                onClick = {
                    exporting = true
                    scope.launch {
                        try {
                            onShareImage(layer.toImageBitmap())
                        } finally {
                            exporting = false
                        }
                    }
                },
                enabled = !exporting,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(Res.string.share_as_image))
            }
            OutlinedButton(onClick = onShareText, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.share_as_text))
            }
        }
    }
}

/** Card da Palavra do Dia (360 × 450 dp no espaço [CardDensity]). Cores fixas: igual no tema claro e escuro. */
@Composable
private fun DailyWordShareCard(dailyWord: DailyWord) {
    val verse = "“${dailyWord.passage.text}”"
    val verseSize = shareCardVerseFontSize(verse.length)
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF14233A), Color(0xFF2E4A6B), Color(0xFF4B3F6B))))
            .padding(horizontal = 28.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(Res.string.daily_word_label).uppercase(),
            style = TextStyle(color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
        )
        Spacer(Modifier.height(4.dp))
        Text(formatLongDate(dailyWord.date), style = TextStyle(color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp))

        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                verse,
                style = TextStyle(
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontSize = verseSize.sp,
                    lineHeight = (verseSize * 1.4f).sp,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 14,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            // Referência + sigla da tradução: atribuição exigida pela licença (docs/bible-content-licensing.md).
            Text(
                "${dailyWord.passage.reference.label} · ${dailyWord.passage.translationCode}",
                style = TextStyle(color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
            )
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.2f)))
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(CrossIcon, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
            Text(
                stringResource(Res.string.app_name),
                style = TextStyle(color = Color.White, fontFamily = FontFamily.Serif, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            )
            Text("·", style = TextStyle(color = Color.White.copy(alpha = 0.5f), fontSize = 13.sp))
            Text(stringResource(Res.string.share_card_cta), style = TextStyle(color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp))
        }
    }
}
