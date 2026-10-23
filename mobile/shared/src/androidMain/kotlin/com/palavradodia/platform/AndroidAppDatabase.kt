package com.palavradodia.platform

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.palavradodia.core.database.APP_DATABASE_NAME
import com.palavradodia.core.database.AppDatabase
import kotlinx.coroutines.Dispatchers

internal fun createAppDatabase(context: Context): AppDatabase {
    val appContext = context.applicationContext
    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = appContext.getDatabasePath(APP_DATABASE_NAME).absolutePath,
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
