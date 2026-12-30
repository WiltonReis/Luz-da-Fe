package br.com.fatcatstudio.luzdafe.feature.playlists.data

import br.com.fatcatstudio.luzdafe.feature.playlists.domain.Playlist
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.moved
import br.com.fatcatstudio.luzdafe.feature.playlists.domain.validatePlaylistName
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Hoje: em memória (protótipo). Depois: banco local + sincronização em `/api/v1/users/me/playlists`.
 * Playlists de orações revelam convicção religiosa (dado sensível — docs/privacy.md).
 */
interface PlaylistRepository {
    val playlists: StateFlow<List<Playlist>>

    /** @throws IllegalArgumentException se o nome for inválido (ver [validatePlaylistName]). */
    fun create(name: String): Playlist
    fun delete(playlistId: String)
    fun addPrayer(playlistId: String, prayerId: String)
    fun removePrayer(playlistId: String, prayerId: String)

    /** Leva a oração da posição [from] para [to]. Posição inválida não muda nada. */
    fun movePrayer(playlistId: String, from: Int, to: Int)

    /** Apaga todas (exclusão de conta). */
    fun clear()
}

class InMemoryPlaylistRepository : PlaylistRepository {
    private val state = MutableStateFlow<List<Playlist>>(emptyList())
    override val playlists: StateFlow<List<Playlist>> = state.asStateFlow()
    private var nextId = 1

    override fun create(name: String): Playlist {
        require(validatePlaylistName(name) == null) { "Invalid playlist name" }
        val playlist = Playlist(id = "pl-${nextId++}", name = name.trim(), prayerIds = emptyList())
        state.update { it + playlist }
        return playlist
    }

    override fun delete(playlistId: String) {
        state.update { list -> list.filterNot { it.id == playlistId } }
    }

    override fun addPrayer(playlistId: String, prayerId: String) = edit(playlistId) {
        if (prayerId in it.prayerIds) it else it.copy(prayerIds = it.prayerIds + prayerId)
    }

    override fun removePrayer(playlistId: String, prayerId: String) = edit(playlistId) {
        it.copy(prayerIds = it.prayerIds - prayerId)
    }

    override fun movePrayer(playlistId: String, from: Int, to: Int) = edit(playlistId) {
        it.copy(prayerIds = it.prayerIds.moved(from, to))
    }

    override fun clear() {
        state.value = emptyList()
    }

    private fun edit(playlistId: String, change: (Playlist) -> Playlist) {
        state.update { list -> list.map { if (it.id == playlistId) change(it) else it } }
    }
}
