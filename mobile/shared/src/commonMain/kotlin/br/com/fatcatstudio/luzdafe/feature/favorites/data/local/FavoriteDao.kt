package br.com.fatcatstudio.luzdafe.feature.favorites.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites", primaryKeys = ["type", "item_id"])
data class FavoriteEntity(
    val type: String,
    @ColumnInfo(name = "item_id") val itemId: String,
    @ColumnInfo(name = "created_at") val createdAtEpochMillis: Long,
)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE type = :type AND item_id = :itemId)")
    suspend fun exists(type: String, itemId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE type = :type AND item_id = :itemId")
    suspend fun delete(type: String, itemId: String)

    @Query("DELETE FROM favorites")
    suspend fun deleteAll()
}
