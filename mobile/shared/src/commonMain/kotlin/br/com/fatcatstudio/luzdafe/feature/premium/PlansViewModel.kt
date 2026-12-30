package br.com.fatcatstudio.luzdafe.feature.premium

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Plan
import br.com.fatcatstudio.luzdafe.core.entitlement.PurchaseVerifier
import br.com.fatcatstudio.luzdafe.core.platform.BillingClientFacade
import br.com.fatcatstudio.luzdafe.core.platform.PremiumOffer
import br.com.fatcatstudio.luzdafe.core.platform.PurchaseResult
import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.core.session.SignInOutcome
import br.com.fatcatstudio.luzdafe.core.session.UserSession
import br.com.fatcatstudio.luzdafe.core.session.asProblem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlansUiState(
    val isLoadingOffers: Boolean = true,
    val offers: List<PremiumOffer> = emptyList(),
    /** Plano-base cuja compra está em andamento; `null` quando nada está sendo comprado. */
    val purchasingBasePlanId: String? = null,
    val purchaseFailed: Boolean = false,
    /** Por que o login necessário para assinar não deu certo; `null` se deu ou se a pessoa desistiu. */
    val signInProblem: SignInOutcome? = null,
    val currentPlan: Plan = Plan.FREE,
    val session: UserSession? = null,
) {
    val isBusy: Boolean get() = purchasingBasePlanId != null
}

/**
 * Fluxo de assinatura: (login, se necessário — D-003) → compra na loja → verificação no backend → entitlements.
 * O app nunca se considera Premium só porque a loja respondeu sucesso (ADR-006).
 */
class PlansViewModel(
    private val billing: BillingClientFacade,
    private val verifier: PurchaseVerifier,
    private val signIn: suspend () -> SignInOutcome,
    private val entitlementStore: EntitlementStore,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val local = MutableStateFlow(PlansUiState())

    val uiState: StateFlow<PlansUiState> = combine(
        local,
        entitlementStore.entitlements,
        sessionStore.session,
    ) { state, entitlements, session ->
        state.copy(currentPlan = entitlements.plan, session = session)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), local.value)

    init {
        viewModelScope.launch {
            val offers = billing.getPremiumOffers()
            local.update { it.copy(isLoadingOffers = false, offers = offers) }
        }
    }

    fun subscribe(offer: PremiumOffer) {
        if (local.value.isBusy) return
        viewModelScope.launch {
            local.update { it.copy(purchasingBasePlanId = offer.basePlanId, purchaseFailed = false, signInProblem = null) }
            val signInOutcome = if (sessionStore.session.value == null) signIn() else SignInOutcome.SIGNED_IN
            if (signInOutcome != SignInOutcome.SIGNED_IN) {
                local.update { it.copy(purchasingBasePlanId = null, signInProblem = signInOutcome.asProblem()) }
                return@launch
            }
            when (val result = billing.purchase(offer)) {
                is PurchaseResult.Success -> entitlementStore.update(verifier.verify(result.purchaseToken))
                PurchaseResult.Cancelled -> Unit
                is PurchaseResult.Failed -> local.update { it.copy(purchaseFailed = true) }
            }
            local.update { it.copy(purchasingBasePlanId = null) }
        }
    }
}
