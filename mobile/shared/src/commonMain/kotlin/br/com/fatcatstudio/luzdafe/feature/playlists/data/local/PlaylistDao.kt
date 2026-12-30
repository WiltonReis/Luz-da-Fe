package br.com.fatcatstudio.luzdafe.feature.playlists.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAtEpochMillis: Long,
)

/** Oração dentro de uma playlist; [position] começa em 0 e não tem buracos. */
@Entity(
    tableName = "playlist_prayers",
    primaryKeys = ["playlist_id", "prayer_id"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlist_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("playlist_id")],
)
data class PlaylistPrayerEntity(
    @ColumnInfo(name = "playlist_id") val playlistId: String,
    @ColumnInfo(name = "prayer_id") val prayerId: String,
    val position: Int,
)

data class PlaylistWithPrayers(
    @Embedded val playlist: PlaylistEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["playlist_id"])
    val prayers: List<PlaylistPrayerEntity>,
)

@Dao
interface PlaylistDao {
    @Transaction
    @Query("SELECT * FROM playlists ORDER BY created_at, id")
    fun observeAll(): Flow<List<PlaylistWithPrayers>>

    @Query("SELECT prayer_id FROM playlist_prayers WHERE playlist_id = :playlistId ORDER BY position")
    suspend fun prayerIds(playlistId: String): List<String>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: String)

    @Query("DELETE FROM playlist_prayers WHERE playlist_id = :playlistId")
    suspend fun deletePrayers(playlistId: String)

    @Insert
    suspend fun insertPrayers(prayers: List<PlaylistPrayerEntity>)

    /** Grava a playlist com exatamente estas orações, nesta ordem. */
    @Transaction
    suspend fun replacePrayers(playlistId: String, prayerIds: List<String>) {
        deletePrayers(playlistId)
        insertPrayers(prayerIds.mapIndexed { index, id -> PlaylistPrayerEntity(playlistId, id, index) })
    }

    @Transaction
    suspend fun delete(playlistId: String) {
        deletePrayers(playlistId)
        deletePlaylist(playlistId)
    }

    @Query("DELETE FROM playlist_prayers")
    suspend fun deleteAllPrayers()

    @Query("DELETE FROM playlists")
    suspend fun deleteAllPlaylists()

    @Transaction
    suspend fun deleteAll() {
        deleteAllPrayers()
        deleteAllPlaylists()
    }
}
