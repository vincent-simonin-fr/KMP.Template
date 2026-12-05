package com.example.kmptemplate.features.live.ui

import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.testing.FakeFavoriteRepository
import com.example.kmptemplate.features.live.domain.StationRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.orbitmvi.orbit.test.testWithInternalState

// Règles d'affichage de Direct. orbit-test échoue s'il reste un état non vérifié à la fin d'un test :
// « aucun expectInternalState » veut donc dire « aucun nouvel état ».
class LiveViewModelTest {

    private val offline = IOException("hors ligne")

    private val station = Station("1", "FIP", tags = emptyList(), logoUrl = null)

    @Test
    fun startupShowsCachedStationsWithTheirFavoriteState() = runTest {
        val viewModel = LiveViewModel(
            FakeStations(cache = listOf(station)),
            FakeFavoriteRepository(listOf(station))
        )
        viewModel.testWithInternalState(this) {
            runOnCreate()
            expectInternalState(LiveState.Content(listOf(station), favoriteIds = setOf("1")))
            cancelAndIgnoreRemainingItems() // observe() suit la base sans fin
        }
    }

    @Test
    fun offlineWithoutCacheShowsError() = runTest {
        LiveViewModel(FakeStations(failure = offline), FakeFavoriteRepository())
            .testWithInternalState(this) {
                containerHost.load().join()
                expectInternalState(LiveState.Error)
            }
    }

    @Test
    fun offlineWithCacheKeepsTheList() = runTest {
        val content = LiveState.Content(listOf(station))
        LiveViewModel(
            FakeStations(cache = listOf(station), failure = offline),
            FakeFavoriteRepository()
        )
            .testWithInternalState(this, initialState = content) {
                containerHost.load().join()
            }
    }

    @Test
    fun retryGoesThroughLoading() = runTest {
        LiveViewModel(FakeStations(failure = offline), FakeFavoriteRepository())
            .testWithInternalState(this, initialState = LiveState.Error) {
                containerHost.retry()
                expectInternalState(LiveState.Loading)
                expectInternalState(LiveState.Error)
                cancelAndIgnoreRemainingItems() // observe() relancée suit la base sans fin
            }
    }

    @Test
    fun toggleFavoriteAddsThenRemoves() = runTest {
        val favorites = FakeFavoriteRepository()
        LiveViewModel(
            FakeStations(),
            favorites
        ).testWithInternalState(this, initialState = LiveState.Content(listOf(station))) {
            containerHost.toggleFavorite(station).join()
            assertEquals(listOf(station), favorites.favorites.value)
        }
        LiveViewModel(FakeStations(), favorites)
            .testWithInternalState(
                this,
                initialState = LiveState.Content(listOf(station), favoriteIds = setOf("1"))
            ) {
                containerHost.toggleFavorite(station).join()
                assertEquals(emptyList(), favorites.favorites.value)
            }
    }

    @Test
    fun unexpectedErrorShowsErrorWithoutCrashing() = runTest {
        // Erreur non prévue (réponse HTML d'un portail Wi-Fi, bug) : l'écran propose « Réessayer » au lieu de
        // rester sur le chargement, puis uncaughtExceptionHandler reçoit l'exception (Sentry) sans plantage.
        LiveViewModel(
            FakeStations(failure = IllegalArgumentException("bug")),
            FakeFavoriteRepository()
        )
            .testWithInternalState(this) {
                containerHost.load().join()
                expectInternalState(LiveState.Error)
            }
    }

    // Erreur SQLite : l'observation s'arrête. « Réessayer » doit la relancer, pas seulement le réseau.
    @Test
    fun databaseReadErrorShowsErrorThenRetryReadsAgain() = runTest {
        val stations = FakeStations(cache = listOf(station))
        stations.readFailure = IllegalStateException("SQLite")
        LiveViewModel(stations, FakeFavoriteRepository()).testWithInternalState(this) {
            runOnCreate()
            expectInternalState(LiveState.Error)

            stations.readFailure = null
            containerHost.retry()
            expectInternalState(LiveState.Loading)
            expectInternalState(LiveState.Content(listOf(station)))
            cancelAndIgnoreRemainingItems()
        }
    }

    // StationRepository appartient à la feature : son fake reste ici, pas dans core/testing.
    private class FakeStations(
        cache: List<Station> = emptyList(),
        private val failure: Exception? = null
    ) : StationRepository {
        private val stations = MutableStateFlow(cache)
        var readFailure: Throwable? = null
        override fun observeStations(): Flow<List<Station>> =
            stations.onStart { readFailure?.let { throw it } }
        override suspend fun refresh() {
            failure?.let { throw it }
        }
    }
}
