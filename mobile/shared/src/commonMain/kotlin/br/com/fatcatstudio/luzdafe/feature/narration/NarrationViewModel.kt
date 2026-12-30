package br.com.fatcatstudio.luzdafe.feature.narration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.narration.NarrationController
import br.com.fatcatstudio.luzdafe.feature.dailyword.data.DailyWordRepository
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

data class NarrationUiState(
    val dailyWord: DailyWord? = null,
    val isLocked: Boolean = true,
    val isPlaying: Boolean = false,
    val positionMillis: Long = 0,
    val durationMillis: Long = 0,
    val speed: Float = 1f,
) {
    val progress: Float get() = if (durationMillis == 0L) 0f else positionMillis / durationMillis.toFloat()
}

/**
 * Palavra do Dia narrada (botão central). Exclusiva para Premium — sem opção de anúncio
 * (para liberar por anúncio, passar `rewardedAds` ao [NarrationController]).
 */
class NarrationViewModel(
    private val repository: DailyWordRepository,
    entitlementStore: EntitlementStore,
    private val today: () -> LocalDate,
) : ViewModel() {

    private val player = NarrationController(viewModelScope, entitlementStore, rewardedAds = null)
    private val dailyWord = MutableStateFlow<DailyWord?>(null)

    val uiState: StateFlow<NarrationUiState> = combine(dailyWord, player.state) { word, playback ->
        NarrationUiState(
            dailyWord = word,
            isLocked = !playback.canPlay,
            isPlaying = playback.isPlaying,
            positionMillis = playback.positionMillis,
            durationMillis = playback.durationMillis,
            speed = playback.speed,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NarrationUiState())

    init {
        viewModelScope.launch {
            val word = repository.getDailyWord(today())
            dailyWord.value = word
            word?.let { player.setText(it.narrationText()) }
        }
    }

    fun togglePlay() = player.togglePlay()

    fun cycleSpeed() = player.cycleSpeed()
}

private fun DailyWord.narrationText(): String =
    listOf(title, passage.text, passage.reference.label, reflection, prayer.title, prayer.body).joinToString(" ")
