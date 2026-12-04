package com.example.kmptemplate.core.common

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

// Dossier des fichiers de l'app sur iOS (base Room, réglages DataStore) : une seule définition pour tous.
// Application Support et non Documents : Documents est réservé aux fichiers de l'utilisateur (visible, sauvegardé
// dans iCloud) ; Apple peut refuser une app qui y range des données recréables comme un cache.
@OptIn(ExperimentalForeignApi::class)
fun appSupportDirectory(): String {
    val url = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true, // n'existe pas au premier lancement
        error = null
    )
    return requireNotNull(url?.path)
}
