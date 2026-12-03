package com.example.appmobiletemplate.core.infrastructure.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource

// coerceInputValues : une valeur d'enum inconnue (renommée ou supprimée dans une autre version)
// prend la valeur par défaut du champ au lieu de rendre tout le fichier illisible.
internal val settingsJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

// Comment AppSettings est écrit dans le fichier, et relu. Ici : du JSON via kotlinx.serialization.
internal object AppSettingsSerializer : OkioSerializer<AppSettings> {


    override val defaultValue = AppSettings()

    override suspend fun readFrom(source: BufferedSource): AppSettings =
        try {
            settingsJson.decodeFromString(source.readUtf8())
        } catch (e: SerializationException) {
            throw CorruptionException("Fichier de réglages illisible", e) // DataStore le signale au lieu de planter plus loin
        }

    override suspend fun writeTo(t: AppSettings, sink: BufferedSink) {
        sink.writeUtf8(settingsJson.encodeToString(t))
    }
}
