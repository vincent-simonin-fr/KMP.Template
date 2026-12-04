package com.example.kmptemplate.core.infrastructure.datastore

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem

// Un fichier de réglages illisible (tronqué, vide) ne doit pas faire planter l'app à chaque lancement :
// il est remplacé par les réglages par défaut.
class CorruptSettingsFileTest {

    @Test
    fun unreadableFileIsReplacedByDefaults() = runBlocking {
        val path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "settings-${Random.nextLong()}.json"
        FileSystem.SYSTEM.write(path) { writeUtf8("{\"themeMode\":") }
        try {
            val settings = createSettingsDataStore(path.toString()).data.first()
            assertEquals(AppSettings(), settings)
        } finally {
            FileSystem.SYSTEM.delete(path)
        }
    }
}
