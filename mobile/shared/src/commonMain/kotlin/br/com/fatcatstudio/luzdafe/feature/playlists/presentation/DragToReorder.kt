package br.com.fatcatstudio.luzdafe.feature.playlists.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Arrastar para reordenar itens de uma `LazyColumn`, identificados pela `key` de cada item.
 * A tela decide a troca em [onMove] (devolve `false` se o alvo não é reordenável) e grava o
 * resultado em [onDragEnd]. Perto das bordas, a lista rola sozinha.
 */
@Stable
class DragToReorderState internal constructor(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val autoScrollEdgePx: Float,
    private val maxAutoScrollPx: Float,
    private val onMove: (fromKey: Any, toKey: Any) -> Boolean,
    private val onDragEnd: (key: Any) -> Unit,
) {
    var draggingKey: Any? by mutableStateOf(null)
        private set
    private var settlingKey: Any? by mutableStateOf(null)

    /** Onde o item estava na tela ao começar + quanto o dedo andou: o topo do item "na mão". */
    private var startOffset by mutableFloatStateOf(0f)
    private var dragDelta by mutableFloatStateOf(0f)

    /** Após uma troca, espera a lista se rearranjar antes de procurar outra. */
    private var awaitedIndex: Int? = null
    private var autoScrollJob: Job? = null
    private var settleJob: Job? = null
    private val settle = Animatable(0f)

    private fun visibleItem(key: Any?): LazyListItemInfo? =
        listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    fun isLifted(key: Any): Boolean = key == draggingKey || key == settlingKey

    /** Deslocamento a desenhar no item, em relação a onde a lista o posicionou. */
    fun translationOf(key: Any): Float = when (key) {
        draggingKey -> visibleItem(key)?.let { startOffset + dragDelta - it.offset } ?: 0f
        settlingKey -> settle.value
        else -> 0f
    }

    internal fun start(key: Any) {
        val item = visibleItem(key) ?: return
        settleJob?.cancel()
        settlingKey = null
        draggingKey = key
        startOffset = item.offset.toFloat()
        dragDelta = 0f
        awaitedIndex = null
    }

    internal fun drag(deltaY: Float) {
        if (draggingKey == null) return
        dragDelta += deltaY
        swapIfNeeded()
        if (autoScrollJob?.isActive != true && autoScrollSpeed() != 0f) {
            autoScrollJob = scope.launch { autoScroll() }
        }
    }

    internal fun end() {
        val key = draggingKey ?: return
        val remaining = translationOf(key)
        autoScrollJob?.cancel()
        draggingKey = null
        onDragEnd(key)
        // O item desliza até o lugar em vez de saltar.
        settlingKey = key
        settleJob = scope.launch {
            settle.snapTo(remaining)
            settle.animateTo(0f)
            settlingKey = null
        }
    }

    private fun swapIfNeeded() {
        val dragging = visibleItem(draggingKey) ?: return
        if (awaitedIndex != null && dragging.index != awaitedIndex) return
        awaitedIndex = null
        val center = startOffset + dragDelta + dragging.size / 2f
        val target = listState.layoutInfo.visibleItemsInfo.firstOrNull {
            it.key != dragging.key && center >= it.offset && center < it.offset + it.size
        } ?: return
        // A LazyColumn mantém o primeiro item visível ancorado pela key; sem isto a lista "pula" junto.
        val firstIndex = listState.firstVisibleItemIndex
        val firstOffset = listState.firstVisibleItemScrollOffset
        if (onMove(dragging.key, target.key)) {
            awaitedIndex = target.index
            if (firstIndex == dragging.index || firstIndex == target.index) {
                listState.requestScrollToItem(firstIndex, firstOffset)
            }
        }
    }

    private suspend fun autoScroll() {
        while (draggingKey != null) {
            val speed = autoScrollSpeed()
            if (speed == 0f || listState.dispatchRawDelta(speed) == 0f) return
            swapIfNeeded()
            withFrameNanos { }
        }
    }

    private fun autoScrollSpeed(): Float {
        val dragging = visibleItem(draggingKey) ?: return 0f
        val info = listState.layoutInfo
        val top = startOffset + dragDelta
        val bottom = top + dragging.size
        val lowerEdge = info.viewportEndOffset - autoScrollEdgePx
        val upperEdge = info.viewportStartOffset + autoScrollEdgePx
        return when {
            bottom > lowerEdge -> ((bottom - lowerEdge) / autoScrollEdgePx).coerceAtMost(1f) * maxAutoScrollPx
            top < upperEdge -> -((upperEdge - top) / autoScrollEdgePx).coerceAtMost(1f) * maxAutoScrollPx
            else -> 0f
        }
    }
}

@Composable
fun rememberDragToReorderState(
    listState: LazyListState,
    onMove: (fromKey: Any, toKey: Any) -> Boolean,
    onDragEnd: (key: Any) -> Unit,
): DragToReorderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentOnMove by rememberUpdatedState(onMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    return remember(listState, scope, density) {
        DragToReorderState(
            listState = listState,
            scope = scope,
            autoScrollEdgePx = with(density) { 64.dp.toPx() },
            maxAutoScrollPx = with(density) { 12.dp.toPx() },
            onMove = { from, to -> currentOnMove(from, to) },
            onDragEnd = { currentOnDragEnd(it) },
        )
    }
}

/**
 * Torna o elemento uma alça de arrasto do item [key]. Com [afterLongPress] o arrasto só começa
 * depois de tocar e segurar (para o card inteiro, que também é clicável); sem, começa na hora.
 * Aplique **depois** de `clickable` para que soltar após arrastar não conte como clique.
 */
@Composable
fun Modifier.dragToReorder(state: DragToReorderState, key: Any, afterLongPress: Boolean): Modifier {
    val haptics = LocalHapticFeedback.current
    return pointerInput(state, key, afterLongPress) {
        val onDragStart = { _: Offset ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            state.start(key)
        }
        if (afterLongPress) {
            detectDragGesturesAfterLongPress(
                onDragStart = onDragStart,
                onDragEnd = state::end,
                onDragCancel = state::end,
                onDrag = { change, amount -> change.consume(); state.drag(amount.y) },
            )
        } else {
            detectDragGestures(
                onDragStart = onDragStart,
                onDragEnd = state::end,
                onDragCancel = state::end,
                onDrag = { change, amount -> change.consume(); state.drag(amount.y) },
            )
        }
    }
}
