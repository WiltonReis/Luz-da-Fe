package br.com.fatcatstudio.luzdafe.core.narration

import br.com.fatcatstudio.luzdafe.core.ads.UnlockProblem
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NarrationAccess {
    /** Assinante com [Feature.AUDIO_NARRATION]. */
    PREMIUM,

    /** Gratuito que assistiu a um anúncio premiado; vale até [NarrationController.release]. */
    UNLOCKED_BY_AD,

    /** Gratuito: pode liberar assistindo a um anúncio premiado. */
    AD_REQUIRED,

    /** Gratuito sem opção de anúncio: só com Premium. */
    PREMIUM_REQUIRED,
}

data class NarrationState(
    val access: NarrationAccess = NarrationAccess.PREMIUM_REQUIRED,
    val isPlaying: Boolean = false,
    val positionMillis: Long = 0,
    val durationMillis: Long = 0,
    val speed: Float = 1f,
    val isOfferingAd: Boolean = false,
    val isWatchingAd: Boolean = false,
    val unlockProblem: UnlockProblem? = null,
) {
    val canPlay: Boolean get() = access == NarrationAccess.PREMIUM || access == NarrationAccess.UNLOCKED_BY_AD
    val progress: Float get() = if (durationMillis == 0L) 0f else positionMillis / durationMillis.toFloat()
}

private val Speeds = listOf(0.75f, 1f, 1.25f, 1.5f)
private const val TICK_MILLIS = 250L
private const val WORDS_PER_MINUTE = 150

/** Duração estimada da narração (~150 palavras/min, ritmo de leitura em voz alta). */
fun estimateNarrationMillis(text: String): Long {
    val words = text.split(Regex("\\s+")).count { it.isNotBlank() }
    return words * 60_000L / WORDS_PER_MINUTE
}

/**
 * Player de narração por IA reutilizável (Palavra do Dia, orações) — PROTÓTIPO (ADR-010).
 *
 * Regras de acesso: Premium ouve direto; plano gratuito ouve após assistir a um anúncio premiado
 * (se [rewardedAds] for informado), liberação que dura até [release] (ex.: sair da tela).
 *
 * A reprodução é simulada (só o progresso avança). No app real, o áudio virá do backend/CDN e será
 * tocado por um player de mídia da plataforma (Media3 / AVPlayer) atrás de uma interface em core/platform.
 */
class NarrationController(
    private val scope: CoroutineScope,
    private val entitlementStore: EntitlementStore,
    private val rewardedAds: RewardedAds?,
) {
    private val local = MutableStateFlow(NarrationState())
    private val unlockedByAd = MutableStateFlow(false)
    private var playJob: Job? = null

    val state: StateFlow<NarrationState> = combine(
        local,
        entitlementStore.entitlements,
        unlockedByAd,
    ) { state, entitlements, unlocked ->
        state.copy(access = accessFor(entitlements, unlocked))
    }.stateIn(scope, SharingStarted.Eagerly, local.value)

    init {
        // Perdeu o Premium enquanto ouvia: para (a não ser que tenha liberado por anúncio).
        scope.launch {
            entitlementStore.entitlements.collect { if (!canPlayNow()) pause() }
        }
    }

    fun setText(text: String) {
        pause()
        local.update { it.copy(positionMillis = 0, durationMillis = estimateNarrationMillis(text)) }
    }

    fun togglePlay() {
        when {
            local.value.isPlaying -> pause()
            canPlayNow() -> play()
            rewardedAds != null -> local.update { it.copy(isOfferingAd = true, unlockProblem = null) }
        }
    }

    /** Chamado só depois de o usuário aceitar explicitamente (política de anúncios premiados). */
    fun watchAdToListen() {
        val ads = rewardedAds ?: return
        if (local.value.isWatchingAd) return
        local.update { it.copy(isWatchingAd = true, unlockProblem = null) }
        scope.launch {
            when (ads.show()) {
                RewardedAdResult.REWARD_EARNED -> {
                    unlockedByAd.value = true
                    local.update { it.copy(isWatchingAd = false, isOfferingAd = false) }
                    play()
                }
                RewardedAdResult.DISMISSED_EARLY ->
                    local.update { it.copy(isWatchingAd = false, unlockProblem = UnlockProblem.AD_NOT_COMPLETED) }
                RewardedAdResult.NOT_AVAILABLE ->
                    local.update { it.copy(isWatchingAd = false, unlockProblem = UnlockProblem.NO_AD_AVAILABLE) }
            }
        }
    }

    fun dismissOffer() {
        local.update { it.copy(isOfferingAd = false, unlockProblem = null) }
    }

    fun cycleSpeed() {
        local.update { it.copy(speed = Speeds[(Speeds.indexOf(it.speed) + 1) % Speeds.size]) }
    }

    /** Usuário saiu do conteúdo: para e a liberação por anúncio deixa de valer. */
    fun release() {
        pause()
        unlockedByAd.value = false
        dismissOffer()
    }

    private fun accessFor(entitlements: Entitlements, unlocked: Boolean): NarrationAccess = when {
        entitlements.has(Feature.AUDIO_NARRATION) -> NarrationAccess.PREMIUM
        unlocked -> NarrationAccess.UNLOCKED_BY_AD
        rewardedAds != null -> NarrationAccess.AD_REQUIRED
        else -> NarrationAccess.PREMIUM_REQUIRED
    }

    private fun canPlayNow(): Boolean =
        entitlementStore.entitlements.value.has(Feature.AUDIO_NARRATION) || unlockedByAd.value

    private fun play() {
        val state = local.value
        if (state.durationMillis == 0L) return
        if (state.positionMillis >= state.durationMillis) local.update { it.copy(positionMillis = 0) }
        local.update { it.copy(isPlaying = true) }
        playJob = scope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val current = local.value
                val next = (current.positionMillis + (TICK_MILLIS * current.speed).toLong()).coerceAtMost(current.durationMillis)
                local.update { it.copy(positionMillis = next) }
                if (next >= current.durationMillis) {
                    local.update { it.copy(isPlaying = false) }
                    break
                }
            }
        }
    }

    private fun pause() {
        playJob?.cancel()
        playJob = null
        local.update { it.copy(isPlaying = false) }
    }
}
