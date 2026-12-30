package br.com.fatcatstudio.luzdafe.feature.playlists.data.local

import br.com.fatcatstudio.luzdafe.core.database.SerialWriter
import br.com.fatcatstudio.luzdafe.feature.playlists.data.PlaylistRepository
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.Playlist
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.moved
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.validatePlaylistName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlin.time.Clock
import kotlin.uuid.Uuid

/** Playlists gravadas no aparelho. Depois: também sincronizadas em `/api/v1/users/me/playlists`. */
class LocalPlaylistRepository(
    private val dao: PlaylistDao,
    scope: CoroutineScope,
    private val clock: Clock,
) : PlaylistRepository {

    private val writer = SerialWriter(scope)

    override val playlists: StateFlow<List<Playlist>> = dao.observeAll()
        .map { rows -> rows.map { it.toModel() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override fun create(name: String): Playlist {
        require(validatePlaylistName(name) == null) { "Invalid playlist name" }
        val playlist = Playlist(id = Uuid.random().toString(), name = name.trim(), prayerIds = emptyList())
        writer.enqueue {
            dao.insertPlaylist(PlaylistEntity(playlist.id, playlist.name, clock.now().toEpochMilliseconds()))
        }
        return playlist
    }

    override fun delete(playlistId: String) = writer.enqueue { dao.delete(playlistId) }

    override fun addPrayer(playlistId: String, prayerId: String) = editPrayers(playlistId) {
        if (prayerId in it) it else it + prayerId
    }

    override fun removePrayer(playlistId: String, prayerId: String) = editPrayers(playlistId) { it - prayerId }

    override fun movePrayer(playlistId: String, from: Int, to: Int) = editPrayers(playlistId) { it.moved(from, to) }

    override fun clear() = writer.enqueue { dao.deleteAll() }

    /** Lê a ordem gravada, aplica a mudança e regrava (posições sempre 0..n-1). */
    private fun editPrayers(playlistId: String, change: (List<String>) -> List<String>) = writer.enqueue {
        val current = dao.prayerIds(playlistId)
        val updated = change(current)
        if (updated != current) dao.replacePrayers(playlistId, updated)
    }

    private fun PlaylistWithPrayers.toModel() = Playlist(
        id = playlist.id,
        name = playlist.name,
        prayerIds = prayers.sortedBy { it.position }.map { it.prayerId },
    )
}
