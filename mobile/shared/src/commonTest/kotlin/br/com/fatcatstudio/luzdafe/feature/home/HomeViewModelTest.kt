package br.com.fatcatstudio.luzdafe.feature.home

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.ads.UnlockProblem
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAdResult
import br.com.fatcatstudio.luzdafe.core.platform.RewardedAds
import br.com.fatcatstudio.luzdafe.feature.dailyword.domain.DailyWordAccessPolicy
import br.com.fatcatstudio.luzdafe.feature.favorites.data.InMemoryFavoritesRepository
import br.com.fatcatstudio.luzdafe.prototype.SampleDailyWordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val today = LocalDate(2026, 10, 21)
    private val oldDay = LocalDate(2026, 9, 1)
    private val entitlements = EntitlementStore()
    private val rewardedAds = FakeRewardedAds(RewardedAdResult.REWARD_EARNED)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): HomeViewModel {
        val vm = HomeViewModel(
            repository = SampleDailyWordRepository(),
            favorites = InMemoryFavoritesRepository(),
            accessPolicy = DailyWordAccessPolicy(freeDaysIncludingToday = 7, archiveStart = LocalDate(2026, 1, 1)),
            entitlementStore = entitlements,
            rewardedAds = rewardedAds,
            today = { today },
        )
        backgroundScope.launch { vm.uiState.collect {} }
        return vm
    }

    private val HomeViewModel.state get() = uiState.value

    @Test
    fun selectingAnAccessibleDateLoadsItsDailyWord() = runTest(dispatcher) {
        val vm = viewModel()

        vm.selectDate(LocalDate(2026, 10, 17))
        advanceUntilIdle()

        assertEquals(LocalDate(2026, 10, 17), vm.state.dailyWord?.date)
        assertNull(vm.state.pendingUnlock)
    }

    @Test
    fun freeUserSelectingOldDateIsOfferedAnAdAndStaysOnCurrentDay() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        vm.selectDate(oldDay)
        advanceUntilIdle()

        assertEquals(oldDay, vm.state.pendingUnlock)
        assertEquals(today, vm.state.selectedDate)
        assertEquals(0, rewardedAds.showCalls) // nada é exibido sem o usuário aceitar
    }

    @Test
    fun watchingTheAdToTheEndOpensTheDay() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectDate(oldDay)

        vm.watchAdToUnlock()
        advanceUntilIdle()

        assertEquals(oldDay, vm.state.selectedDate)
        assertEquals(oldDay, vm.state.dailyWord?.date)
        assertNull(vm.state.pendingUnlock)
    }

    @Test
    fun closingTheAdEarlyKeepsTheDayLockedWithoutPenalty() = runTest(dispatcher) {
        rewardedAds.result = RewardedAdResult.DISMISSED_EARLY
        val vm = viewModel()
        vm.selectDate(oldDay)

        vm.watchAdToUnlock()
        advanceUntilIdle()

        assertEquals(today, vm.state.selectedDate)
        assertEquals(oldDay, vm.state.pendingUnlock)
        assertEquals(UnlockProblem.AD_NOT_COMPLETED, vm.state.unlockProblem)
    }

    @Test
    fun unavailableAdIsReported() = runTest(dispatcher) {
        rewardedAds.result = RewardedAdResult.NOT_AVAILABLE
        val vm = viewModel()
        vm.selectDate(oldDay)

        vm.watchAdToUnlock()
        advanceUntilIdle()

        assertEquals(today, vm.state.selectedDate)
        assertEquals(UnlockProblem.NO_AD_AVAILABLE, vm.state.unlockProblem)
    }

    @Test
    fun leavingTheUnlockedDayRequiresAnotherAdToReturn() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectDate(oldDay)
        vm.watchAdToUnlock()
        advanceUntilIdle()

        vm.selectDate(today)
        advanceUntilIdle()
        vm.selectDate(oldDay)
        advanceUntilIdle()

        assertEquals(today, vm.state.selectedDate)
        assertEquals(oldDay, vm.state.pendingUnlock)
    }

    @Test
    fun leavingTheScreenRelocksAndReturnsToToday() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectDate(oldDay)
        vm.watchAdToUnlock()
        advanceUntilIdle()

        vm.onLeaveScreen()
        advanceUntilIdle()

        assertEquals(today, vm.state.selectedDate)
        vm.selectDate(oldDay)
        advanceUntilIdle()
        assertEquals(oldDay, vm.state.pendingUnlock)
    }

    @Test
    fun dismissingTheOfferKeepsEverythingAsIs() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectDate(oldDay)

        vm.dismissUnlockOffer()
        advanceUntilIdle()

        assertNull(vm.state.pendingUnlock)
        assertEquals(today, vm.state.selectedDate)
    }

    @Test
    fun premiumUserOpensOldDatesWithoutAds() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()

        vm.selectDate(oldDay)
        advanceUntilIdle()

        assertEquals(oldDay, vm.state.dailyWord?.date)
        assertNull(vm.state.pendingUnlock)
        assertEquals(0, rewardedAds.showCalls)
    }

    @Test
    fun previousArrowBeyondFreeWindowOffersAnAdForThatDay() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectDate(LocalDate(2026, 10, 15))
        advanceUntilIdle()

        assertTrue(vm.state.canGoToPrevious)
        vm.showPreviousDay()
        advanceUntilIdle()

        assertEquals(LocalDate(2026, 10, 14), vm.state.pendingUnlock)
    }

    @Test
    fun losingPremiumWhileOnOldDateReturnsToToday() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        vm.selectDate(oldDay)
        advanceUntilIdle()

        entitlements.update(Entitlements.Free)
        advanceUntilIdle()

        assertEquals(today, vm.state.selectedDate)
    }

    private class FakeRewardedAds(var result: RewardedAdResult) : RewardedAds {
        var showCalls = 0
        override suspend fun show(): RewardedAdResult {
            showCalls++
            return result
        }
    }
}
