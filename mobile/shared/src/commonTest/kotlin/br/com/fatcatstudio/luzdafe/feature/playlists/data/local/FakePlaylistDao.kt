package br.com.fatcatstudio.luzdafe.feature.playlists.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/** DAO em memória para testes no host (o Room com SQLite empacotado roda só no aparelho). */
class FakePlaylistDao : PlaylistDao {
    private val playlists = MutableStateFlow<List<PlaylistEntity>>(emptyList())
    private val items = MutableStateFlow<List<PlaylistPrayerEntity>>(emptyList())

    fun positions(playlistId: String) = items.value.filter { it.playlistId == playlistId }.sortedBy { it.position }.map { it.position }

    override fun observeAll(): Flow<List<PlaylistWithPrayers>> = combine(playlists, items) { lists, all ->
        lists.sortedBy { it.createdAtEpochMillis }.map { p -> PlaylistWithPrayers(p, all.filter { it.playlistId == p.id }) }
    }

    override suspend fun prayerIds(playlistId: String) =
        items.value.filter { it.playlistId == playlistId }.sortedBy { it.position }.map { it.prayerId }

    override suspend fun insertPlaylist(playlist: PlaylistEntity) {
        playlists.value = playlists.value + playlist
    }

    override suspend fun deletePlaylist(playlistId: String) {
        playlists.value = playlists.value.filterNot { it.id == playlistId }
    }

    override suspend fun deletePrayers(playlistId: String) {
        items.value = items.value.filterNot { it.playlistId == playlistId }
    }

    override suspend fun insertPrayers(prayers: List<PlaylistPrayerEntity>) {
        items.value = items.value + prayers
    }

    override suspend fun deleteAllPrayers() {
        items.value = emptyList()
    }

    override suspend fun deleteAllPlaylists() {
        playlists.value = emptyList()
    }
}
