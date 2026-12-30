package br.com.fatcatstudio.luzdafe.feature.favorites.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InMemoryFavoritesRepositoryTest {

    private val key = FavoriteKey(FavoriteType.PRAYER, "p1")

    @Test
    fun toggleAddsThenRemoves() {
        val repository = InMemoryFavoritesRepository()

        repository.toggle(key)
        assertEquals(setOf(key), repository.favorites.value)

        repository.toggle(key)
        assertTrue(repository.favorites.value.isEmpty())
    }

    @Test
    fun sameIdWithDifferentTypeIsADifferentFavorite() {
        val repository = InMemoryFavoritesRepository(setOf(key))

        repository.toggle(FavoriteKey(FavoriteType.DAILY_WORD, "p1"))

        assertEquals(2, repository.favorites.value.size)
    }
}
