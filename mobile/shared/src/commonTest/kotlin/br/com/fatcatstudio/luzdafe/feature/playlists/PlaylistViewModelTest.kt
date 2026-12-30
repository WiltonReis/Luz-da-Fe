package br.com.fatcatstudio.luzdafe.feature.playlists

import br.com.fatcatstudio.luzdafe.core.entitlement.EntitlementStore
import br.com.fatcatstudio.luzdafe.core.entitlement.Entitlements
import br.com.fatcatstudio.luzdafe.core.narration.NarrationAccess
import br.com.fatcatstudio.luzdafe.core.narration.estimateNarrationMillis
import br.com.fatcatstudio.luzdafe.feature.playlists.data.InMemoryPlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.ReadingItem
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.buildReadingSequence
import br.com.fatcatstudio.luzdafe.feature.playlists.presentation.PlaylistViewModel
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.Prayer
import br.com.fatcatstudio.luzdafe.prototype.SamplePrayerRepository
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
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PlaylistViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val entitlements = EntitlementStore()
    private val playlists = InMemoryPlaylistRepository()
    private val prayers = SamplePrayerRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel(vararg prayerIds: String): PlaylistViewModel {
        val playlist = playlists.create("Minha lista")
        prayerIds.forEach { playlists.addPrayer(playlist.id, it) }
        return PlaylistViewModel(playlist.id, playlists, prayers, entitlements).also { vm ->
            backgroundScope.launch { vm.uiState.collect {} }
            backgroundScope.launch { vm.narration.collect {} }
        }
    }

    @Test
    fun loadsPrayersInPlaylistOrderWithTotalReadingTime() = runTest(dispatcher) {
        val vm = viewModel("t-our-father", "p-meal-1", "t-creed")
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(listOf("t-our-father", "p-meal-1", "t-creed"), state.prayers.map { it.id })
        assertEquals(3, state.totalMinutes)
    }

    @Test
    fun freeUserCannotNarrateThePlaylist() = runTest(dispatcher) {
        val vm = viewModel("t-our-father", "p-meal-1")
        advanceUntilIdle()

        vm.playAll()
        runCurrent()

        assertEquals(NarrationAccess.PREMIUM_REQUIRED, vm.narration.value.access)
        assertFalse(vm.narration.value.isPlaying)
        assertNull(vm.uiState.value.currentIndex)
    }

    @Test
    fun premiumNarrationAdvancesToTheNextPrayerAutomatically() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel("t-glory-be", "p-meal-1")
        advanceUntilIdle()
        val first = vm.uiState.value.prayers.first()

        vm.playAll()
        runCurrent()
        assertEquals(0, vm.uiState.value.currentIndex)

        advanceTimeBy(narrationMillis(first) + 1_000)
        runCurrent()

        assertEquals(1, vm.uiState.value.currentIndex)
        assertTrue(vm.narration.value.isPlaying)
    }

    @Test
    fun queueStopsAfterTheLastPrayer() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel("t-glory-be")
        advanceUntilIdle()

        vm.playAll()
        advanceTimeBy(narrationMillis(vm.uiState.value.prayers.single()) + 5_000)
        runCurrent()

        assertFalse(vm.narration.value.isPlaying)
        assertFalse(vm.uiState.value.isQueueActive)
    }

    @Test
    fun nextAndPreviousMoveThroughTheQueue() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel("t-glory-be", "p-meal-1", "t-creed")
        advanceUntilIdle()
        vm.playAll()

        vm.next()
        vm.next()
        vm.next() // já está na última: não passa do fim
        runCurrent()
        assertEquals(2, vm.uiState.value.currentIndex)

        vm.previous()
        runCurrent()
        assertEquals(1, vm.uiState.value.currentIndex)
    }

    @Test
    fun removingAPrayerUpdatesTheList() = runTest(dispatcher) {
        val vm = viewModel("t-our-father", "p-meal-1")
        advanceUntilIdle()

        vm.removePrayer("t-our-father")
        advanceUntilIdle()

        assertEquals(listOf("p-meal-1"), vm.uiState.value.prayers.map { it.id })
    }

    @Test
    fun movingAPrayerReordersTheList() = runTest(dispatcher) {
        val vm = viewModel("t-our-father", "p-meal-1", "t-creed")
        advanceUntilIdle()

        vm.movePrayer(from = 2, to = 0)
        advanceUntilIdle()

        assertEquals(listOf("t-creed", "t-our-father", "p-meal-1"), vm.uiState.value.prayers.map { it.id })
    }

    @Test
    fun queueKeepsNarratingTheSamePrayerAfterAMove() = runTest(dispatcher) {
        entitlements.update(Entitlements.Premium)
        val vm = viewModel("t-glory-be", "p-meal-1", "t-creed")
        advanceUntilIdle()
        vm.playAll()
        vm.next()
        runCurrent()
        assertEquals("p-meal-1", vm.uiState.value.currentPrayer?.id)

        vm.movePrayer(from = 1, to = 2) // a que está tocando desce
        runCurrent()
        assertEquals("p-meal-1", vm.uiState.value.currentPrayer?.id)
        assertEquals(2, vm.uiState.value.currentIndex)

        vm.movePrayer(from = 2, to = 0) // outra passa por cima dela
        vm.movePrayer(from = 1, to = 0)
        runCurrent()
        assertEquals("p-meal-1", vm.uiState.value.currentPrayer?.id)
        assertTrue(vm.narration.value.isPlaying)
    }

    @Test
    fun readingSequenceShowsBannerEveryTwoPrayersForFreeUsersOnly() {
        val list = List(5) { Prayer("p$it", "Oração $it", "Texto", category = null) }

        val free = buildReadingSequence(list, showAds = true)
        val premium = buildReadingSequence(list, showAds = false)

        assertEquals(
            listOf("P", "P", "AD", "P", "P", "AD", "P"),
            free.map { if (it is ReadingItem.Ad) "AD" else "P" },
        )
        assertTrue(premium.none { it is ReadingItem.Ad })
        assertEquals(5, premium.size)
    }

    @Test
    fun readingSequenceNeverEndsWithAnAd() {
        val list = List(4) { Prayer("p$it", "Oração $it", "Texto", category = null) }

        assertTrue(buildReadingSequence(list, showAds = true).last() is ReadingItem.PrayerItem)
    }

    private fun narrationMillis(prayer: Prayer) = estimateNarrationMillis("${prayer.title}. ${prayer.body}")
}
