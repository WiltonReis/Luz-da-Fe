package br.com.fatcatstudio.luzdafe.feature.premium

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.entitlement.Plan
import br.com.fatcatstudio.luzdafe.core.entitlement.PurchaseVerifier
import br.com.fatcatstudio.luzdafe.core.platform.BillingClientFacade
import br.com.fatcatstudio.luzdafe.core.platform.BillingPeriod
import br.com.fatcatstudio.luzdafe.core.platform.PremiumOffer
import br.com.fatcatstudio.luzdafe.core.platform.PurchaseResult
import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.core.session.SignInOutcome
import br.com.fatcatstudio.luzdafe.core.session.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PlansViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val entitlements = EntitlementStore()
    private val sessions = SessionStore()
    private val verifier = FakeVerifier()
    private val monthly = PremiumOffer("premium", "monthly", "R$ 7,90", BillingPeriod.MONTHLY)
    private val yearly = PremiumOffer("premium", "yearly", "R$ 79,90", BillingPeriod.YEARLY)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        offers: List<PremiumOffer> = listOf(monthly),
        purchase: PurchaseResult = PurchaseResult.Success("token-1"),
        signIn: SignInOutcome = SignInOutcome.SIGNED_IN,
        billing: FakeBilling = FakeBilling(offers, purchase),
    ) = PlansViewModel(
        billing,
        verifier,
        signIn = { signIn.also { if (it == SignInOutcome.SIGNED_IN) sessions.signedIn(UserSession("Ana")) } },
        entitlements,
        sessions,
    )

    /** uiState usa WhileSubscribed: precisa de um coletor ativo para refletir mudanças. */
    private fun TestScope.observe(vm: PlansViewModel) = backgroundScope.launch { vm.uiState.collect {} }

    @Test
    fun listsEveryOfferReturnedByTheStore() = runTest(dispatcher) {
        val vm = viewModel(offers = listOf(monthly, yearly))
        observe(vm)

        advanceUntilIdle()

        assertFalse(vm.uiState.value.isLoadingOffers)
        assertEquals(listOf(monthly, yearly), vm.uiState.value.offers)
    }

    @Test
    fun reflectsCurrentPlanFromEntitlements() = runTest(dispatcher) {
        val vm = viewModel()
        observe(vm)
        advanceUntilIdle()
        assertEquals(Plan.FREE, vm.uiState.value.currentPlan)

        entitlements.update(Entitlements.Premium)
        advanceUntilIdle()

        assertEquals(Plan.PREMIUM, vm.uiState.value.currentPlan)
    }

    @Test
    fun purchasesTheChosenOfferAndBecomesPremiumOnlyAfterVerification() = runTest(dispatcher) {
        sessions.signedIn(UserSession("Ana"))
        val billing = FakeBilling(listOf(monthly, yearly), PurchaseResult.Success("token-1"))
        val vm = viewModel(billing = billing)

        vm.subscribe(yearly)
        advanceUntilIdle()

        assertEquals(yearly, billing.purchasedOffer)
        assertEquals("token-1", verifier.verifiedToken)
        assertEquals(Plan.PREMIUM, entitlements.entitlements.value.plan)
    }

    @Test
    fun signsInBeforePurchasingWhenThereIsNoSession() = runTest(dispatcher) {
        val vm = viewModel()

        vm.subscribe(monthly)
        advanceUntilIdle()

        assertNotNull(sessions.session.value)
        assertEquals(Plan.PREMIUM, entitlements.entitlements.value.plan)
    }

    @Test
    fun cancelledSignInDoesNotStartPurchase() = runTest(dispatcher) {
        val billing = FakeBilling(listOf(monthly), PurchaseResult.Success("token-1"))
        val vm = viewModel(signIn = SignInOutcome.CANCELLED, billing = billing)

        vm.subscribe(monthly)
        advanceUntilIdle()

        assertNull(billing.purchasedOffer)
        assertNull(verifier.verifiedToken)
        assertEquals(Plan.FREE, entitlements.entitlements.value.plan)
    }

    @Test
    fun explainsWhyTheSignInFailedButNotACancellation() = runTest(dispatcher) {
        val offline = viewModel(signIn = SignInOutcome.OFFLINE)
        observe(offline)
        offline.subscribe(monthly)
        advanceUntilIdle()
        assertEquals(SignInOutcome.OFFLINE, offline.uiState.value.signInProblem)

        val cancelled = viewModel(signIn = SignInOutcome.CANCELLED)
        observe(cancelled)
        cancelled.subscribe(monthly)
        advanceUntilIdle()
        assertNull(cancelled.uiState.value.signInProblem)
    }

    @Test
    fun failedPurchaseKeepsFreePlanAndFlagsError() = runTest(dispatcher) {
        sessions.signedIn(UserSession("Ana"))
        val vm = viewModel(purchase = PurchaseResult.Failed("billing unavailable"))
        observe(vm)

        vm.subscribe(monthly)
        advanceUntilIdle()

        assertEquals(Plan.FREE, entitlements.entitlements.value.plan)
        assertTrue(vm.uiState.value.purchaseFailed)
        assertNull(vm.uiState.value.purchasingBasePlanId)
    }

    class FakeBilling(
        private val offers: List<PremiumOffer>,
        private val purchase: PurchaseResult,
    ) : BillingClientFacade {
        var purchasedOffer: PremiumOffer? = null
        override suspend fun getPremiumOffers() = offers
        override suspend fun purchase(offer: PremiumOffer): PurchaseResult {
            purchasedOffer = offer
            return purchase
        }
    }

    private class FakeVerifier : PurchaseVerifier {
        var verifiedToken: String? = null
        override suspend fun verify(purchaseToken: String): Entitlements {
            verifiedToken = purchaseToken
            return Entitlements.Premium
        }
    }
}
