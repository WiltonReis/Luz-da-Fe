package br.com.fatcatstudio.luzdafe.feature.favorites

import br.com.fatcatstudio.luzdafe.core.session.SessionStore
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.InMemoryFavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.favorites.presentation.FavoritesViewModel
import br.com.fatcatstudio.luzdafe.prototype.SampleDailyWordRepository
import br.com.fatcatstudio.luzdafe.prototype.SamplePrayerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val favorites = InMemoryFavoritesRepository(
        setOf(
            FavoriteKey(FavoriteType.PRAYER, "t-our-father"),
            FavoriteKey(FavoriteType.PRAYER, "p-meal-1"),
            FavoriteKey(FavoriteType.DAILY_WORD, "2026-10-20"),
        ),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun unfavoritingRemovesItemsFromTheList() = runTest(dispatcher) {
        val vm = FavoritesViewModel(favorites, SamplePrayerRepository(), SampleDailyWordRepository(), SessionStore())
        backgroundScope.launch { vm.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.prayers.size)
        assertEquals(1, vm.uiState.value.dailyWords.size)

        vm.unfavoritePrayer("t-our-father")
        vm.unfavoriteDailyWord(vm.uiState.value.dailyWords.single())
        advanceUntilIdle()

        assertEquals(listOf("p-meal-1"), vm.uiState.value.prayers.map { it.id })
        assertTrue(vm.uiState.value.dailyWords.isEmpty())
    }
}
