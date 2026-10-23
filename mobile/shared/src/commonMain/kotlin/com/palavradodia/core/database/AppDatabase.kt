package com.palavradodia.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.palavradodia.core.preferences.local.UserPreferencesDao
import com.palavradodia.core.preferences.local.UserPreferencesEntity
import com.palavradodia.feature.favorites.data.local.FavoriteDao
import com.palavradodia.feature.favorites.data.local.FavoriteEntity
import com.palavradodia.feature.playlists.data.local.PlaylistDao
import com.palavradodia.feature.playlists.data.local.PlaylistEntity
import com.palavradodia.feature.playlists.data.local.PlaylistPrayerEntity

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
