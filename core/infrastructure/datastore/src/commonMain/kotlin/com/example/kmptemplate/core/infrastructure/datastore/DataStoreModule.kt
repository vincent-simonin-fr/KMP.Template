package com.example.kmptemplate.core.infrastructure.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.core.okio.OkioStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import okio.FileSystem
import okio.IOException
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module

// Chaque plateforme fournit le DataStore avec le chemin de son fichier (seule partie qui diffère).
internal expect val dataStorePlatformModule: Module

val dataStoreModule = module {
    includes(dataStorePlatformModule)
}

internal const val SETTINGS_FILE_NAME = "settings.json"

// Une seule instance par fichier (single Koin) : DataStore refuse deux instances actives sur le même fichier.
internal fun createSettingsDataStore(path: String): DataStore<AppSettings> =
    DataStoreFactory.create(
        // Fichier illisible (CorruptionException du sérialiseur) : remplacé par les réglages par défaut.
        // Sans cela, l'app planterait à chaque lancement (doc Android DataStore, ReplaceFileCorruptionHandler).
        corruptionHandler = ReplaceFileCorruptionHandler { AppSettings() },
        storage = OkioStorage(
            fileSystem = FileSystem.SYSTEM,
            serializer = AppSettingsSerializer,
            producePath = { path.toPath() }
        )
    )

// Réglages à lire : une erreur de lecture (disque, droits) donne les réglages par défaut au lieu de faire
// planter l'app au lancement ; toute autre erreur est un bug et remonte (doc Android DataStore, « Handle
// exceptions while reading data »). okio.IOException : celle que lève OkioStorage, sur Android comme sur iOS.
val DataStore<AppSettings>.settings: Flow<AppSettings>
    get() = data.catch { if (it is IOException) emit(AppSettings()) else throw it }
