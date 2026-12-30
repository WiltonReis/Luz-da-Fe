package br.com.fatcatstudio.luzdafe.feature.prayer

import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteKey
import br.com.fatcatstudio.luzdafe.feature.favorites.data.FavoriteType
import br.com.fatcatstudio.luzdafe.feature.favorites.data.InMemoryFavoritesRepository
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCategory
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.PrayerCollection
import br.com.fatcatstudio.luzdafe.feature.prayer.domain.readingMinutes
import br.com.fatcatstudio.luzdafe.feature.prayer.presentation.PrayersViewModel
import br.com.fatcatstudio.luzdafe.prototype.SamplePrayerRepository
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PrayersViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = SamplePrayerRepository()
    private val favorites = InMemoryFavoritesRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel() = PrayersViewModel(repository, favorites).also { vm ->
        backgroundScope.launch { vm.uiState.collect {} }
    }

    @Test
    fun startsOnEverydayTabWithOnlyEverydayPrayers() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(PrayerCollection.EVERYDAY, state.collection)
        assertTrue(state.prayers.isNotEmpty())
        assertTrue(state.prayers.all { it.collection == PrayerCollection.EVERYDAY })
    }

    @Test
    fun filtersByCategory() = runTest(dispatcher) {
        val vm = viewModel()

        vm.selectCategory(PrayerCategory.MEAL)
        advanceUntilIdle()

        val prayers = vm.uiState.value.prayers
        assertTrue(prayers.size >= 2)
        assertTrue(prayers.all { it.category == PrayerCategory.MEAL })
    }

    @Test
    fun traditionalTabListsClassicPrayers() = runTest(dispatcher) {
        val vm = viewModel()
        vm.selectCategory(PrayerCategory.MEAL)

        vm.selectCollection(PrayerCollection.TRADITIONAL)
        advanceUntilIdle()

        val titles = vm.uiState.value.prayers.map { it.title }
        assertTrue(vm.uiState.value.prayers.all { it.collection == PrayerCollection.TRADITIONAL })
        assertTrue("Pai Nosso" in titles)
        assertTrue("Ave-Maria" in titles)
        assertTrue("Credo" in titles)
    }

    @Test
    fun favoritingFromTheListIsReflectedInState() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()
        val prayer = vm.uiState.value.prayers.first()

        vm.toggleFavorite(prayer.id)
        advanceUntilIdle()

        assertTrue(FavoriteKey(FavoriteType.PRAYER, prayer.id) in favorites.favorites.value)
        assertTrue(prayer.id in vm.uiState.value.favoriteIds)
    }

    @Test
    fun everyCategoryHasSeveralPrayersOfDifferentLengths() = runTest {
        PrayerCategory.entries.forEach { category ->
            val prayers = repository.getPrayers(PrayerCollection.EVERYDAY, category)
            val wordCounts = prayers.map { it.body.split(" ").size }
            assertTrue(prayers.size >= 2, "$category precisa de ao menos 2 orações")
            assertTrue(wordCounts.max() >= wordCounts.min() * 2, "$category precisa de orações curtas e longas")
        }
    }

    @Test
    fun traditionalCollectionHasTheClassicPrayersWithTheirOrigin() = runTest {
        val traditional = repository.getPrayers(PrayerCollection.TRADITIONAL)
        val titles = traditional.map { it.title }

        listOf(
            "Sinal da Cruz", "Vinde, Espírito Santo", "O Anjo do Senhor (Angelus)", "Rainha do Céu",
            "À vossa proteção", "Lembrai-vos", "Magnificat", "Alma de Cristo", "Ato de contrição",
            "Bênção de Arão", "Pelos que já partiram",
        ).forEach { assertTrue(it in titles, "falta a oração tradicional \"$it\"") }

        traditional.forEach { prayer ->
            assertTrue(!prayer.source.isNullOrBlank(), "\"${prayer.title}\" precisa indicar a origem (D-022)")
        }
    }

    @Test
    fun biblicalTraditionalPrayersCreditTheBibleTranslation() = runTest {
        val biblical = repository.getPrayers(PrayerCollection.TRADITIONAL)
            .filter { it.title == "Magnificat" || it.title == "Bênção de Arão" }

        assertEquals(2, biblical.size)
        biblical.forEach { assertTrue("BLIVRE" in it.source.orEmpty(), "\"${it.title}\" deve atribuir a Bíblia Livre") }
    }

    @Test
    fun readingTimeRoundsUpAndIsAtLeastOneMinute() = runTest {
        val prayer = repository.prayer("p-meal-1")

        assertEquals(1, prayer.readingMinutes())
        assertEquals(2, prayer.copy(body = List(181) { "p" }.joinToString(" ")).readingMinutes())
    }

    private suspend fun SamplePrayerRepository.prayer(id: String) = getPrayer(id)!!
}
