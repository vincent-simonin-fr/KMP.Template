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
            expectInternalState(LibraryState.Content(listOf(station)))
            cancelAndIgnoreRemainingItems() // la collecte des favoris ne s'arrête jamais
        }
    }

    // Erreur SQLite : « Réessayer » plutôt qu'un écran vide sans fin ; l'erreur part aussi vers Sentry.
    @Test
    fun readErrorShowsErrorThenRetryReadsAgain() = runTest {
        val favorites = FakeFavoriteRepository(listOf(station))
        favorites.readFailure = IllegalStateException("SQLite")
        LibraryViewModel(favorites).testWithInternalState(this) {
            runOnCreate()
            expectInternalState(LibraryState.Error)

            favorites.readFailure = null
            containerHost.retry()
            expectInternalState(LibraryState.Loading)
            expectInternalState(LibraryState.Content(listOf(station)))
            cancelAndIgnoreRemainingItems()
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
