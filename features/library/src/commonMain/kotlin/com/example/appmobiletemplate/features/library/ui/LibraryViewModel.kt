package com.example.appmobiletemplate.features.library.ui

import androidx.lifecycle.ViewModel
import com.example.appmobiletemplate.core.common.uncaughtExceptionHandler
import com.example.appmobiletemplate.core.domain.FavoriteRepository
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class LibraryViewModel(private val favorites: FavoriteRepository) :
    ViewModel(),
    OrbitContainerHost<LibraryState, LibraryState, Nothing> {

    override val container = orbitContainer<LibraryState, Nothing>(
        LibraryState(),
        buildSettings = { exceptionHandler = uncaughtExceptionHandler }
    ) {
        favorites.observeFavorites().collect { reduce { state.copy(favorites = it) } }
    }

    fun remove(stationId: String) = intent { favorites.remove(stationId) }
}
