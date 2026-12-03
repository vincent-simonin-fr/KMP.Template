package com.example.kmptemplate.features.library.ui

import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.testing.FakeFavoriteRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.orbitmvi.orbit.test.testWithInternalState

class LibraryViewModelTest {

    private val station = Station("1", "FIP", tags = emptyList(), logoUrl = null)

    @Test
    fun showsStoredFavorites() = runTest {
        LibraryViewModel(FakeFavoriteRepository(listOf(station))).testWithInternalState(this) {
            runOnCreate()
            expectInternalState(LibraryState(favorites = listOf(station)))
            cancelAndIgnoreRemainingItems() // la collecte des favoris ne s'arrête jamais
        }
    }

    @Test
    fun removeDeletesTheFavorite() = runTest {
        val favorites = FakeFavoriteRepository(listOf(station))
        LibraryViewModel(favorites).testWithInternalState(this) {
            containerHost.remove("1").join()
            assertEquals(emptyList(), favorites.favorites.value)
        }
    }
}
