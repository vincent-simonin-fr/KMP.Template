package com.example.appmobiletemplate.core.infrastructure.database.di

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.appmobiletemplate.core.infrastructure.database.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

// Chaque plateforme fournit le RoomDatabase.Builder (l'emplacement du fichier diffère).
internal expect val databasePlatformModule: Module

internal const val DATABASE_NAME = "app.db"

val databaseModule = module {
    includes(databasePlatformModule)
    single {
        get<RoomDatabase.Builder<AppDatabase>>()
            .setDriver(BundledSQLiteDriver()) // même SQLite sur Android et iOS
            .build()
    }
    single { get<AppDatabase>().stationDao() }
    single { get<AppDatabase>().favoriteDao() }
}
