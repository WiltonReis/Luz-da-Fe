package br.com.fatcatstudio.luzdafe.feature.narration

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.narration.estimateNarrationMillis
import br.com.fatcatstudio.luzdafe.prototype.SampleDailyWordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NarrationViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val entitlements = EntitlementStore()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(): NarrationViewModel {
        val vm = NarrationViewModel(
            repository = SampleDailyWordRepository(),
            entitlementStore = entitlements,
            today = { LocalDate(2026, 10, 22) },
        )
        backgroundScope.launch { vm.uiState.collect {} }
        return vm
    }

    private val NarrationViewModel.state get() = uiState.value

    @Test
    fun loadsTodaysDailyWordWithEstimatedDuration() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        assertNotNull(vm.state.dailyWord)
        assertTrue(vm.state.durationMillis > 0)
    }

    @Test
    fun freeUserSeesPlayerLockedAndCannotPlay() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        vm.togglePlay()
        runCurrent()

        assertTrue(vm.state.isLocked)
        assertFalse(vm.state.isPlaying)
    }

    @Test
    fun premiumUserPlaysAndProgressAdvances() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        advanceUntilIdle()

        vm.togglePlay()
        advanceTimeBy(5_000)
        runCurrent()

        assertTrue(vm.state.isPlaying)
        assertEquals(5_000, vm.state.positionMillis)
    }

    @Test
    fun pauseStopsProgress() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        advanceUntilIdle()
        vm.togglePlay()
        advanceTimeBy(2_000)
        runCurrent()

        vm.togglePlay()
        advanceTimeBy(5_000)
        runCurrent()

        assertFalse(vm.state.isPlaying)
        assertEquals(2_000, vm.state.positionMillis)
    }

    @Test
    fun fasterSpeedAdvancesProportionally() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        advanceUntilIdle()

        vm.cycleSpeed() // 1.0 -> 1.25
        vm.cycleSpeed() // 1.25 -> 1.5
        vm.togglePlay()
        advanceTimeBy(2_000)
        runCurrent()

        assertEquals(1.5f, vm.state.speed)
        assertEquals(3_000, vm.state.positionMillis)
    }

    @Test
    fun speedCyclesBackToSlowest() = runTest(dispatcher) {
        val vm = viewModel()

        val speeds = (1..4).map { vm.cycleSpeed(); runCurrent(); vm.state.speed }

        assertEquals(listOf(1.25f, 1.5f, 0.75f, 1f), speeds)
    }

    @Test
    fun playbackStopsAtTheEnd() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        advanceUntilIdle()

        vm.togglePlay()
        advanceTimeBy(vm.state.durationMillis + 10_000L)
        runCurrent()

        assertFalse(vm.state.isPlaying)
        assertEquals(vm.state.durationMillis, vm.state.positionMillis)
    }

    @Test
    fun losingPremiumWhilePlayingStopsAndLocks() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel()
        advanceUntilIdle()
        vm.togglePlay()
        advanceTimeBy(1_000)

        entitlements.update(Entitlements.Free)
        advanceTimeBy(1_000)
        runCurrent()

        assertTrue(vm.state.isLocked)
        assertFalse(vm.state.isPlaying)
    }

    @Test
    fun durationEstimateUsesAboutOneHundredFiftyWordsPerMinute() {
        val text = List(150) { "palavra" }.joinToString(" ")

        assertEquals(60_000, estimateNarrationMillis(text))
    }
}
