package com.example.appmobiletemplate.features.live.ui

import com.example.appmobiletemplate.core.domain.FavoriteRepository
import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.features.live.domain.StationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

// Règles d'affichage de Direct : erreur seulement sans cache, cache affiché même hors ligne.
@OptIn(ExperimentalCoroutinesApi::class)
class LiveViewModelTest {

    private val station = Station("1", "FIP", tags = emptyList(), logoUrl = null)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher()) // viewModelScope a besoin d'un Main

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun offlineWithoutCacheShowsError() = runTest {
        val viewModel = LiveViewModel(FakeStations(cache = emptyList(), online = false), FakeFavorites())
        val state = viewModel.container.stateFlow.first { it !is LiveState.Loading }
        assertEquals(LiveState.Error("hors ligne"), state)
    }

    @Test
    fun offlineWithCacheShowsCache() = runTest {
        val viewModel = LiveViewModel(FakeStations(cache = listOf(station), online = false), FakeFavorites())
        viewModel.container.stateFlow.first { it is LiveState.Content }
        viewModel.load().join() // un nouvel échec réseau ne doit pas remplacer le cache par une erreur
        assertEquals(LiveState.Content(listOf(station)), viewModel.container.stateFlow.value)
    }

    private class FakeStations(cache: List<Station>, private val online: Boolean) : StationRepository {
        private val stations = MutableStateFlow(cache)
        override fun observeStations(): Flow<List<Station>> = stations
        override suspend fun refresh() {
            if (!online) error("hors ligne")
        }
    }

    private class FakeFavorites : FavoriteRepository {
        override fun observeFavorites(): Flow<List<Station>> = MutableStateFlow(emptyList())
        override suspend fun add(station: Station) = Unit
        override suspend fun remove(stationId: String) = Unit
    }
}
