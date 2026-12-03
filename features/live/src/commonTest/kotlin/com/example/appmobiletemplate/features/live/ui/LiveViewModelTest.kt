package com.example.appmobiletemplate.features.live.ui

import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.core.testing.FakeFavoriteRepository
import com.example.appmobiletemplate.features.live.domain.StationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.orbitmvi.orbit.test.test
import kotlin.test.Test
import kotlin.test.assertEquals

// Règles d'affichage de Direct. orbit-test échoue s'il reste un état non vérifié à la fin d'un test :
// « aucun expectState » veut donc dire « aucun nouvel état ».
class LiveViewModelTest {

    private val station = Station("1", "FIP", tags = emptyList(), logoUrl = null)

    @Test
    fun startupShowsCachedStationsWithTheirFavoriteState() = runTest {
        val viewModel = LiveViewModel(FakeStations(cache = listOf(station)), FakeFavoriteRepository(listOf(station)))
        viewModel.test(this) {
            runOnCreate()
            expectState(LiveState.Content(listOf(station), favoriteIds = setOf("1")))
            cancelAndIgnoreRemainingItems() // observe() suit la base sans fin
        }
    }

    @Test
    fun offlineWithoutCacheShowsError() = runTest {
        LiveViewModel(FakeStations(online = false), FakeFavoriteRepository()).test(this) {
            containerHost.load().join()
            expectState(LiveState.Error("hors ligne"))
        }
    }

    @Test
    fun offlineWithCacheKeepsTheList() = runTest {
        val content = LiveState.Content(listOf(station))
        LiveViewModel(FakeStations(cache = listOf(station), online = false), FakeFavoriteRepository())
            .test(this, initialState = content) {
                containerHost.load().join()
            }
    }

    @Test
    fun retryGoesThroughLoading() = runTest {
        LiveViewModel(FakeStations(online = false), FakeFavoriteRepository())
            .test(this, initialState = LiveState.Error("ancienne erreur")) {
                containerHost.load().join()
                expectState(LiveState.Loading)
                expectState(LiveState.Error("hors ligne"))
            }
    }

    @Test
    fun toggleFavoriteAddsThenRemoves() = runTest {
        val favorites = FakeFavoriteRepository()
        LiveViewModel(FakeStations(), favorites).test(this, initialState = LiveState.Content(listOf(station))) {
            containerHost.toggleFavorite(station).join()
            assertEquals(listOf(station), favorites.favorites.value)
        }
        LiveViewModel(FakeStations(), favorites)
            .test(this, initialState = LiveState.Content(listOf(station), favoriteIds = setOf("1"))) {
                containerHost.toggleFavorite(station).join()
                assertEquals(emptyList(), favorites.favorites.value)
            }
    }

    // StationRepository appartient à la feature : son fake reste ici, pas dans core/testing.
    private class FakeStations(cache: List<Station> = emptyList(), private val online: Boolean = true) : StationRepository {
        private val stations = MutableStateFlow(cache)
        override fun observeStations(): Flow<List<Station>> = stations
        override suspend fun refresh() {
            if (!online) error("hors ligne")
        }
    }
}
