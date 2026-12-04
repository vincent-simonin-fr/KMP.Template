package com.example.kmptemplate.core.infrastructure.database

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.kmptemplate.core.infrastructure.database.entity.FavoriteEntity
import com.example.kmptemplate.core.infrastructure.database.entity.StationEntity
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

// Vraie base Room en mémoire (doc Room KMP, inMemoryDatabaseBuilder) : les requêtes des DAO sont exécutées,
// pas simulées. iOS seulement : sur Android, la base demande un Context (test sur appareil).
class AppDatabaseTest {

    private val database = Room.inMemoryDatabaseBuilder<AppDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()

    @AfterTest
    fun close() = database.close()

    @Test
    fun replaceAllDropsOldStationsAndKeepsApiOrder() = runBlocking {
        val dao = database.stationDao()
        dao.replaceAll(listOf(station("old", position = 0)))
        dao.replaceAll(listOf(station("b", position = 1), station("a", position = 0)))
        assertEquals(listOf("a", "b"), dao.observeAll().first().map { it.id })
    }

    @Test
    fun favoriteIsStoredOnceThenDeleted() = runBlocking {
        val dao = database.favoriteDao()
        val favorite = FavoriteEntity("1", "FIP", tags = "jazz,groove", logoUrl = null)
        dao.upsert(favorite)
        dao.upsert(favorite)
        assertEquals(listOf(favorite), dao.observeAll().first())
        dao.delete("1")
        assertEquals(emptyList(), dao.observeAll().first())
    }

    private fun station(id: String, position: Int) =
        StationEntity(id, name = id, tags = "", logoUrl = null, position = position)
}
