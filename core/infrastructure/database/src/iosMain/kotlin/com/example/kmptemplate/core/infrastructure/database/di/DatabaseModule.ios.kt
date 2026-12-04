package com.example.kmptemplate.core.infrastructure.database.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.kmptemplate.core.common.appSupportDirectory
import com.example.kmptemplate.core.infrastructure.database.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        Room.databaseBuilder<AppDatabase>(name = "${appSupportDirectory()}/$DATABASE_NAME")
    }
}
