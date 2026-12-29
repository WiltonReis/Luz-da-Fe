package br.com.fatcatstudio.luzdafe.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import br.com.fatcatstudio.luzdafe.core.preferences.local.UserPreferencesDao
import br.com.fatcatstudio.luzdafe.core.preferences.local.UserPreferencesEntity
import br.com.fatcatstudio.luzdafe.feature.favorites.data.local.FavoriteDao
import br.com.fatcatstudio.luzdafe.feature.favorites.data.local.FavoriteEntity
import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.PlaylistDao
import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.PlaylistEntity
import br.com.fatcatstudio.luzdafe.feature.playlists.data.local.PlaylistPrayerEntity

/**
 * Banco local do app (D-013). Favoritos e playlists revelam convicção religiosa: ficam só no
 * aparelho, sem backup automático (`allowBackup=false`) — ver docs/privacy.md.
 * Mudou uma entidade → nova `version` + migração; o schema exportado fica em `shared/schemas/`.
 */
@Database(
    entities = [
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistPrayerEntity::class,
        UserPreferencesEntity::class,
    ],
    version = 1,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun userPreferencesDao(): UserPreferencesDao
}

/** Implementado pelo código gerado do Room em cada target. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

const val APP_DATABASE_NAME = "luz_da_fe.db"
