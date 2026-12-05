package com.example.kmptemplate.core.infrastructure.datastore

import androidx.datastore.core.DataStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import okio.IOException

// Une erreur de lecture (disque, droits) ne doit pas faire planter l'app à chaque lancement : réglages par
// défaut. Toute autre erreur est un bug et doit remonter.
class UnreadableSettingsTest {

    private class FailingDataStore(private val error: Throwable) : DataStore<AppSettings> {
        override val data: Flow<AppSettings> = flow { throw error }
        override suspend fun updateData(
            transform: suspend (t: AppSettings) -> AppSettings
        ): AppSettings = error("non utilisé")
    }

    @Test
    fun readErrorGivesDefaults() = runBlocking {
        assertEquals(AppSettings(), FailingDataStore(IOException("disque")).settings.first())
    }

    @Test
    fun otherErrorIsRethrown() = runBlocking {
        assertFailsWith<IllegalStateException> {
            FailingDataStore(IllegalStateException("bug")).settings.first()
        }
        Unit
    }
}
