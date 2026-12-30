package br.com.fatcatstudio.luzdafe.feature.playlists

import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.FakePlaylistDao
import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.LocalPlaylistRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Clock

@OptIn(ExperimentalCoroutinesApi::class)
class LocalPlaylistRepositoryTest {

    private val dao = FakePlaylistDao()

    private fun TestScope.repository() = LocalPlaylistRepository(dao, backgroundScope, Clock.System)

    @Test
    fun createdPlaylistIsSavedWithTrimmedName() = runTest {
        val repository = repository()

        val created = repository.create("  Noite  ")
        runCurrent()

        assertEquals("Noite", created.name)
        assertEquals(listOf(created), repository.playlists.value)
    }

    @Test
    fun rejectsInvalidName() = runTest {
        assertFailsWith<IllegalArgumentException> { repository().create(" ") }
    }

    @Test
    fun keepsPrayerOrderAcrossAddMoveAndRemove() = runTest {
        val repository = repository()
        val playlist = repository.create("Manhã")
        listOf("p1", "p2", "p3", "p1").forEach { repository.addPrayer(playlist.id, it) }

        repository.movePrayer(playlist.id, from = 2, to = 0)
        repository.removePrayer(playlist.id, "p1")
        runCurrent()

        assertEquals(listOf("p3", "p2"), repository.playlists.value.single().prayerIds)
        assertEquals(listOf(0, 1), dao.positions(playlist.id))
    }

    @Test
    fun deletingRemovesThePlaylistAndItsPrayers() = runTest {
        val repository = repository()
        val keep = repository.create("A")
        val drop = repository.create("B")
        repository.addPrayer(drop.id, "p1")

        repository.delete(drop.id)
        runCurrent()

        assertEquals(listOf(keep.id), repository.playlists.value.map { it.id })
        assertTrue(dao.positions(drop.id).isEmpty())
    }

    @Test
    fun playlistsSurviveANewRepositoryOnTheSameDatabase() = runTest {
        val first = repository()
        val playlist = first.create("Família")
        first.addPrayer(playlist.id, "p9")
        runCurrent()

        val reopened = repository()
        runCurrent()

        assertEquals(listOf("p9"), reopened.playlists.value.single().prayerIds)
    }

    @Test
    fun clearRemovesEveryPlaylistAndItsPrayers() = runTest {
        val repository = repository()
        val playlist = repository.create("A")
        repository.addPrayer(playlist.id, "p1")

        repository.clear()
        runCurrent()

        assertTrue(repository.playlists.value.isEmpty())
        assertTrue(dao.positions(playlist.id).isEmpty())
    }
}
