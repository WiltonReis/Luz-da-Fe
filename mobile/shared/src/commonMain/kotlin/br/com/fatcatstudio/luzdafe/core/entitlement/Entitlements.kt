package br.com.fatcatstudio.luzdafe.core.entitlement

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Plan { FREE, PREMIUM }

enum class Feature {
    AD_FREE,

    /** Todas as Palavras do Dia anteriores (o plano gratuito vê só os últimos 7 dias). */
    FULL_ARCHIVE,

    /** Palavra do Dia narrada por IA (ADR-010; no protótipo, player simulado). */
    AUDIO_NARRATION,
}

/** O que o usuário pode usar agora. A fonte da verdade é o backend (ADR-006). */
data class Entitlements(val plan: Plan, val features: Set<Feature>) {
    fun has(feature: Feature): Boolean = feature in features

    companion object {
        val Free = Entitlements(Plan.FREE, emptySet())
        val Premium = Entitlements(Plan.PREMIUM, setOf(Feature.AD_FREE, Feature.FULL_ARCHIVE, Feature.AUDIO_NARRATION))
    }
}

class EntitlementStore(initial: Entitlements = Entitlements.Free) {
    private val state = MutableStateFlow(initial)
    val entitlements: StateFlow<Entitlements> = state.asStateFlow()

    fun update(entitlements: Entitlements) {
        state.value = entitlements
    }
}

/**
 * Envia a compra para verificação. Implementação real: `POST /api/v1/subscriptions/google-play/purchases`,
 * que consulta a Google Play e devolve os entitlements.
 */
interface PurchaseVerifier {
    suspend fun verify(purchaseToken: String): Entitlements
}
