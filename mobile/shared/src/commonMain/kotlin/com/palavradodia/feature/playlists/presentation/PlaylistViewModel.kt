package com.palavradodia.feature.playlists.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.palavradodia.core.entitlement.EntitlementStore
import com.palavradodia.core.entitlement.Feature
import com.palavradodia.core.narration.NarrationController
import com.palavradodia.core.narration.NarrationState
import com.palavradodia.feature.playlists.data.PlaylistRepository
import com.palavradodia.feature.playlists.domain.Playlist
import com.palavradodia.feature.playlists.domain.ReadingItem
import com.palavradodia.feature.playlists.domain.buildReadingSequence
import com.palavradodia.feature.playlists.domain.positionAfterMove
import com.palavradodia.feature.prayer.data.PrayerRepository
import com.palavradodia.feature.prayer.domain.Prayer
import com.palavradodia.feature.prayer.domain.readingMinutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlaylistUiState(
    val isLoading: Boolean = true,
    val playlist: Playlist? = null,
    val prayers: List<Prayer> = emptyList(),
    /** Oração sendo narrada na fila; `null` se a fila não começou. */
    val currentIndex: Int? = null,
    val isQueueActive: Boolean = false,
    val showAds: Boolean = true,
) {
    val totalMinutes: Int get() = prayers.sumOf { it.readingMinutes() }
    val currentPrayer: Prayer? get() = currentIndex?.let { prayers.getOrNull(it) }
    val readingSequence: List<ReadingItem> get() = buildReadingSequence(prayers, showAds)
}

private data class Loaded(val isLoading: Boolean = true, val playlist: Playlist? = null, val prayers: List<Prayer> = emptyList())

private data class Queue(val index: Int? = null, val active: Boolean = false)

/**
 * Tela de uma playlist: lista, leitura em sequência (todos; com banners no gratuito) e
 * narração da playlist inteira (Premium), avançando sozinha de uma oração para a próxima.
 */
class PlaylistViewModel(
    private val playlistId: String,
    private val playlistRepository: PlaylistRepository,
    private val prayerRepository: PrayerRepository,
    private val entitlementStore: EntitlementStore,
) : ViewModel() {

    private val player = NarrationController(viewModelScope, entitlementStore, rewardedAds = null)
    val narration: StateFlow<NarrationState> = player.state

    private val loaded = MutableStateFlow(Loaded())
    private val queue = MutableStateFlow(Queue())

    val uiState: StateFlow<PlaylistUiState> = combine(loaded, queue, entitlementStore.entitlements) { data, q, entitlements ->
        PlaylistUiState(
            isLoading = data.isLoading,
            playlist = data.playlist,
            prayers = data.prayers,
            currentIndex = q.index,
            isQueueActive = q.active,
            showAds = !entitlements.has(Feature.AD_FREE),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaylistUiState())

    init {
        viewModelScope.launch {
            playlistRepository.playlists
                .map { list -> list.firstOrNull { it.id == playlistId } }
                .distinctUntilChanged()
                .collect { playlist ->
                    val prayers = playlist?.prayerIds?.mapNotNull { prayerRepository.getPrayer(it) }.orEmpty()
                    loaded.value = Loaded(isLoading = false, playlist = playlist, prayers = prayers)
                }
        }
        // Fim de uma oração com a fila ativa: segue para a próxima.
        viewModelScope.launch {
            player.state.collect { s ->
                val finished = !s.isPlaying && s.durationMillis > 0 && s.positionMillis >= s.durationMillis
                if (queue.value.active && finished) advanceAfterFinish()
            }
        }
    }

    /** Narra a playlist do início. Só Premium (a UI leva o gratuito aos Planos). */
    fun playAll() {
        if (!entitlementStore.entitlements.value.has(Feature.AUDIO_NARRATION)) return
        if (loaded.value.prayers.isEmpty()) return
        start(0)
    }

    fun togglePlay() {
        if (queue.value.active) player.togglePlay() else playAll()
    }

    fun next() {
        val index = queue.value.index ?: return
        if (queue.value.active && index < loaded.value.prayers.lastIndex) start(index + 1)
    }

    fun previous() {
        val index = queue.value.index ?: return
        if (queue.value.active && index > 0) start(index - 1)
    }

    fun cycleSpeed() = player.cycleSpeed()

    fun removePrayer(prayerId: String) {
        if (queue.value.active && loaded.value.prayers.getOrNull(queue.value.index ?: -1)?.id == prayerId) stopQueue()
        playlistRepository.removePrayer(playlistId, prayerId)
    }

    /** Reordena a playlist. Com a fila tocando, ela continua na mesma oração, na posição nova. */
    fun movePrayer(from: Int, to: Int) {
        val lastIndex = loaded.value.prayers.lastIndex
        if (from == to || from !in 0..lastIndex || to !in 0..lastIndex) return
        queue.value.index?.let { queue.value = queue.value.copy(index = positionAfterMove(it, from, to)) }
        playlistRepository.movePrayer(playlistId, from, to)
    }

    fun deletePlaylist() {
        stopQueue()
        playlistRepository.delete(playlistId)
    }

    fun onLeaveScreen() = stopQueue()

    private fun start(index: Int) {
        val prayer = loaded.value.prayers.getOrNull(index) ?: return
        queue.value = Queue(index = index, active = true)
        player.setText("${prayer.title}. ${prayer.body}")
        player.togglePlay()
    }

    private fun advanceAfterFinish() {
        val index = queue.value.index ?: return
        if (index < loaded.value.prayers.lastIndex) start(index + 1) else queue.value = queue.value.copy(active = false)
    }

    private fun stopQueue() {
        player.release()
        queue.value = Queue()
    }
}
