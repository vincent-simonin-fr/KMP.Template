package com.example.kmptemplate.features.live.data

import app.cash.turbine.test
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.infrastructure.database.dao.StationDao
import com.example.kmptemplate.core.infrastructure.database.entity.StationEntity
import com.example.kmptemplate.core.infrastructure.network.installDefaults
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.ContentConvertException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException

// API (faux serveur Ktor) → entités → modèle, sans réseau ni base réelle.
class StationRepositoryImplTest {

    private val cached = listOf(
        StationEntity("old", "Ancienne", tags = "", logoUrl = null, position = 0)
    )

    @Test
    fun refreshStoresStationsInApiOrder() = runTest {
        val dao = FakeStationDao()
        val json = """[
            {"stationuuid":"a","name":"FIP","tags":"jazz,music","favicon":"","votes":12},
            {"stationuuid":"b","name":"RFI","favicon":"http://www.rfi.fr/apple-touch-icon.png"}
        ]"""
        repository(json, dao = dao).refresh()
        assertEquals(
            listOf(
                StationEntity("a", "FIP", tags = "jazz,music", logoUrl = null, position = 0),
                StationEntity(
                    "b",
                    "RFI",
                    tags = "",
                    logoUrl = "https://www.rfi.fr/apple-touch-icon.png",
                    position = 1
                )
            ),
            dao.stations.value
        )
    }

    @Test
    fun emptyResponseKeepsTheCache() = runTest {
        val dao = FakeStationDao(cached)
        assertFailsWith<IOException> { repository("[]", dao = dao).refresh() }
        assertEquals(cached, dao.stations.value)
    }

    @Test
    fun serverErrorKeepsTheCache() = runTest {
        val dao = FakeStationDao(cached)
        // Corps valide mais statut 500 : sans expectSuccess, il serait enregistré comme des données.
        val json = """[{"stationuuid":"x","name":"Erreur"}]"""
        assertFailsWith<ResponseException> {
            repository(json, HttpStatusCode.InternalServerError, dao).refresh()
        }
        assertEquals(cached, dao.stations.value)
    }

    // LiveViewModel attrape ces types précis : ce test garantit qu'un JSON illisible arrive bien en ContentConvertException.
    @Test
    fun invalidJsonKeepsTheCache() = runTest {
        val dao = FakeStationDao(cached)
        val invalid = repository("<html>panne</html>", dao = dao)
        assertFailsWith<ContentConvertException> { invalid.refresh() }
        assertEquals(cached, dao.stations.value)
    }

    @Test
    fun observeStationsConvertsEachEmission() = runTest {
        val dao = FakeStationDao()
        repository("[]", dao = dao).observeStations().test {
            // Turbine : une émission à la fois
            assertEquals(emptyList(), awaitItem())
            dao.stations.value = listOf(
                StationEntity(
                    "a",
                    "FIP",
                    tags = " jazz,,music ",
                    logoUrl = "https://fip/logo.png",
                    position = 0
                )
            )
            assertEquals(
                listOf(
                    Station(
                        "a",
                        "FIP",
                        tags = listOf("jazz", "music"),
                        logoUrl = "https://fip/logo.png"
                    )
                ),
                awaitItem()
            )
        }
    }

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun repository(
        json: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        dao: FakeStationDao
    ) = StationRepositoryImpl(
        LiveApi(
            HttpClient(
                MockEngine { respond(json, status, jsonHeaders) }
            ) { installDefaults(appVersion = "1.0", logging = false) }
        ),
        dao
    )

    // replaceAll (méthode par défaut de l'interface) appelle deleteAll puis insertAll.
    private class FakeStationDao(initial: List<StationEntity> = emptyList()) : StationDao {
        val stations = MutableStateFlow(initial)
        override fun observeAll(): Flow<List<StationEntity>> = stations
        override suspend fun deleteAll() {
            stations.value = emptyList()
        }
        override suspend fun insertAll(stations: List<StationEntity>) {
            this.stations.value += stations
        }
    }
}
