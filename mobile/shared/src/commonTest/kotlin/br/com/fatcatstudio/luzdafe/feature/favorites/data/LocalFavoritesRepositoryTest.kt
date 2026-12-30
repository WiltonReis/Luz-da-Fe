package br.com.fatcatstudio.luzdafe.feature.favorites.data

import br.com.fatcatstudio.luzdafe.feature.favorites.data.local.FakeFavoriteDao
import br.com.fatcatstudio.luzdafe.feature.favorites.data.local.LocalFavoritesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock

@OptIn(ExperimentalCoroutinesApi::class)
class LocalFavoritesRepositoryTest {

    private val dao = FakeFavoriteDao()
    private val prayer = FavoriteKey(FavoriteType.PRAYER, "t-our-father")
    private val day = FavoriteKey(FavoriteType.DAILY_WORD, "2026-10-22")

    private fun TestScope.repository() = LocalFavoritesRepository(dao, backgroundScope, Clock.System)

    @Test
    fun toggleAddsAndRemoves() = runTest {
        val repository = repository()

        repository.toggle(prayer)
        repository.toggle(day)
        runCurrent()
        assertEquals(setOf(prayer, day), repository.favorites.value)

        repository.toggle(prayer)
        runCurrent()
        assertEquals(setOf(day), repository.favorites.value)
    }

    @Test
    fun doubleTapEndsWhereItStarted() = runTest {
        val repository = repository()

        repository.toggle(prayer)
        repository.toggle(prayer)
        runCurrent()

        assertEquals(emptySet(), repository.favorites.value)
    }

    @Test
    fun favoritesSurviveANewRepositoryOnTheSameDatabase() = runTest {
        repository().toggle(prayer)
        runCurrent()

        val reopened = repository()
        runCurrent()

        assertEquals(setOf(prayer), reopened.favorites.value)
    }

    @Test
    fun ignoresRowsOfUnknownType() = runTest {
        dao.rows += br.com.fatcatstudio.luzdafe.feature.favorites.data.local.FavoriteEntity("SOMETHING_NEW", "x", 0)

        val repository = repository()
        runCurrent()

        assertEquals(emptySet(), repository.favorites.value)
    }

    @Test
    fun clearRemovesEverything() = runTest {
        val repository = repository()
        repository.toggle(prayer)

        repository.clear()
        runCurrent()

        assertEquals(emptyList(), dao.rows)
    }
}
