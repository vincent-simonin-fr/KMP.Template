package com.example.appmobiletemplate.features.library.ui

import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.core.testing.FakeFavoriteRepository
import kotlinx.coroutines.test.runTest
import org.orbitmvi.orbit.test.test
import kotlin.test.Test
import kotlin.test.assertEquals

class LibraryViewModelTest {

    private val station = Station("1", "FIP", tags = emptyList(), logoUrl = null)

    @Test
    fun showsStoredFavorites() = runTest {
        LibraryViewModel(FakeFavoriteRepository(listOf(station))).test(this) {
            runOnCreate()
            expectState(LibraryState(favorites = listOf(station)))
            cancelAndIgnoreRemainingItems() // la collecte des favoris ne s'arrête jamais
        }
    }

    @Test
    fun removeDeletesTheFavorite() = runTest {
        val favorites = FakeFavoriteRepository(listOf(station))
        LibraryViewModel(favorites).test(this) {
            containerHost.remove("1").join()
            assertEquals(emptyList(), favorites.favorites.value)
        }
    }
}
