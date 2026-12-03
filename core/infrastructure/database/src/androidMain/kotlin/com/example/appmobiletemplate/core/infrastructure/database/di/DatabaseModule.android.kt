package com.example.appmobiletemplate.core.infrastructure.database.di

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.appmobiletemplate.core.infrastructure.database.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val context = get<Context>().applicationContext
        Room.databaseBuilder<AppDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_NAME).absolutePath,
        )
    }
}
