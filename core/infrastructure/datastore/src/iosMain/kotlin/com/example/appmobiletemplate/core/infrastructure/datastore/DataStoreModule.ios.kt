package com.example.appmobiletemplate.core.infrastructure.datastore

import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

internal actual val dataStorePlatformModule: Module = module {
    single { createSettingsDataStore("${appSupportDirectory()}/$SETTINGS_FILE_NAME") }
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
