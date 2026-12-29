package br.com.fatcatstudio.luzdafe.feature.playlists

import br.com.fatcatstudio.luzdafe.feature.playlists.data.InMemoryPlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.PlaylistNameProblem
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.validatePlaylistName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlaylistRepositoryTest {

    private val repository = InMemoryPlaylistRepository()

    @Test
    fun createsPlaylistWithTrimmedNameAndNoPrayers() {
        val playlist = repository.create("  Manhã em família  ")

        assertEquals("Manhã em família", playlist.name)
        assertTrue(playlist.prayerIds.isEmpty())
        assertEquals(listOf(playlist), repository.playlists.value)
    }

    @Test
    fun rejectsBlankOrTooLongNames() {
        assertEquals(PlaylistNameProblem.BLANK, validatePlaylistName("   "))
        assertEquals(PlaylistNameProblem.TOO_LONG, validatePlaylistName("a".repeat(41)))
        assertNull(validatePlaylistName("a".repeat(40)))
        assertFailsWith<IllegalArgumentException> { repository.create("") }
    }

    @Test
    fun addsPrayersInOrderWithoutDuplicates() {
        val playlist = repository.create("Noite")

        repository.addPrayer(playlist.id, "p1")
        repository.addPrayer(playlist.id, "p2")
        repository.addPrayer(playlist.id, "p1")

        assertEquals(listOf("p1", "p2"), repository.playlists.value.single().prayerIds)
    }

    @Test
    fun removesPrayerAndDeletesPlaylist() {
        val a = repository.create("A")
        val b = repository.create("B")
        repository.addPrayer(a.id, "p1")
        repository.addPrayer(a.id, "p2")

        repository.removePrayer(a.id, "p1")
        repository.delete(b.id)

        assertEquals(listOf("p2"), repository.playlists.value.single().prayerIds)
    }

    @Test
    fun eachPlaylistGetsADistinctId() {
        val ids = List(5) { repository.create("Lista $it").id }

        assertEquals(5, ids.toSet().size)
    }

    @Test
    fun movesPrayerToANewPosition() {
        val playlist = repository.create("Manhã")
        listOf("p1", "p2", "p3", "p4").forEach { repository.addPrayer(playlist.id, it) }

        repository.movePrayer(playlist.id, from = 0, to = 2)
        assertEquals(listOf("p2", "p3", "p1", "p4"), repository.playlists.value.single().prayerIds)

        repository.movePrayer(playlist.id, from = 3, to = 0)
        assertEquals(listOf("p4", "p2", "p3", "p1"), repository.playlists.value.single().prayerIds)
    }

    @Test
    fun ignoresMoveOutOfBoundsOrToTheSamePosition() {
        val playlist = repository.create("Manhã")
        listOf("p1", "p2").forEach { repository.addPrayer(playlist.id, it) }

        repository.movePrayer(playlist.id, from = 0, to = 5)
        repository.movePrayer(playlist.id, from = -1, to = 1)
        repository.movePrayer(playlist.id, from = 1, to = 1)

        assertEquals(listOf("p1", "p2"), repository.playlists.value.single().prayerIds)
    }
}
