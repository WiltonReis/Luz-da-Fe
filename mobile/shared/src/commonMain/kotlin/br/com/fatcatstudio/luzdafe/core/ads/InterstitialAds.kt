package br.com.fatcatstudio.luzdafe.core.ads

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.Feature
import br.com.fatcatstudio.luzdafe.core.platform.AdShowResult
import br.com.fatcatstudio.luzdafe.core.platform.InterstitialAds
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * Frequência de anúncios em tela cheia (D-012, revisada em 2026-10-22).
 * TODO: vir do backend (`GET /api/v1/app-config`) para calibrar retenção × receita sem nova versão do app.
 */
data class InterstitialAdConfig(
    /** Um intersticial a cada N orações lidas. */
    val everyNthView: Int = 5,
    /** Intervalo mínimo entre quaisquer anúncios em tela cheia (intersticial ou premiado). */
    val minInterval: Duration = 3.minutes,
    /** Período sem intersticial após instalar (primeira impressão). */
    val newUserGracePeriod: Duration = 24.hours,
) {
    init {
        require(everyNthView > 0) { "everyNthView must be positive" }
    }
}

/**
 * Quando exibir o intersticial. Segue a orientação do AdMob: só em ponto natural de transição
 * (ao sair do conteúdo), nunca a cada ação, com limite de frequência. Nunca para [Feature.AD_FREE].
 */
class InterstitialAdPolicy(
    private val config: InterstitialAdConfig,
    private val installedAt: Instant,
) {
    private var viewsSinceLastAd = 0
    private var lastFullScreenAdAt: Instant? = null

    /** Registra que o usuário terminou de ver um conteúdo e diz se o anúncio deve aparecer agora. */
    fun shouldShowAfterView(now: Instant, entitlements: Entitlements): Boolean {
        if (entitlements.has(Feature.AD_FREE)) return false
        if (now - installedAt < config.newUserGracePeriod) return false
        viewsSinceLastAd++
        val intervalElapsed = lastFullScreenAdAt?.let { now - it >= config.minInterval } ?: true
        return viewsSinceLastAd >= config.everyNthView && intervalElapsed
    }

    /** Chamar quando qualquer anúncio em tela cheia foi de fato exibido (intersticial ou premiado). */
    fun recordFullScreenAd(now: Instant) {
        viewsSinceLastAd = 0
        lastFullScreenAdAt = now
    }
}

/** Liga a regra ao SDK. Chamado na transição conteúdo → lista (ao sair de uma oração). */
class InterstitialAdCoordinator(
    private val policy: InterstitialAdPolicy,
    private val ads: InterstitialAds,
    private val entitlementStore: EntitlementStore,
    private val clock: Clock,
) {
    suspend fun afterContentViewed() {
        if (!policy.shouldShowAfterView(clock.now(), entitlementStore.entitlements.value)) return
        if (ads.show() == AdShowResult.SHOWN) policy.recordFullScreenAd(clock.now())
    }
}

/** Anúncios premiados que contam para a frequência: depois de um, o intersticial espera. */
class PacedRewardedAds(
    private val delegate: RewardedAds,
    private val policy: InterstitialAdPolicy,
    private val clock: Clock,
) : RewardedAds {
    override suspend fun show(): RewardedAdResult {
        val result = delegate.show()
        if (result != RewardedAdResult.NOT_AVAILABLE) policy.recordFullScreenAd(clock.now())
        return result
    }
}
