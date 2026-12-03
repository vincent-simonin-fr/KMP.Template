package com.example.appmobiletemplate.core.infrastructure.database.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.appmobiletemplate.core.infrastructure.database.AppDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        Room.databaseBuilder<AppDatabase>(name = "${appSupportDirectory()}/$DATABASE_NAME")
    }
}

// Application Support et non Documents : Documents est réservé aux fichiers de l'utilisateur (visible, sauvegardé
// dans iCloud) ; Apple peut refuser une app qui y range des données recréables comme un cache.
@OptIn(ExperimentalForeignApi::class)
private fun appSupportDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true, // n'existe pas au premier lancement
        error = null,
    )
    return requireNotNull(url?.path)
}
