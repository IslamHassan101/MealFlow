package com.themeal.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.themeal.data.local.AppDatabase
import com.themeal.data.local.DATABASE_NAME
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

// KoinApplication { } in App.kt registers the application Context automatically on Android.
actual val platformDatabaseModule: Module = module {
    factory<RoomDatabase.Builder<AppDatabase>> {
        val context = androidContext()
        Room.databaseBuilder<AppDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_NAME).absolutePath,
        )
    }
}
