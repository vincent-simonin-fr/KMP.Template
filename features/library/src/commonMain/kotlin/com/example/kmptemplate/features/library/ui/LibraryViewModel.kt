package com.example.kmptemplate.features.library.ui

import androidx.lifecycle.ViewModel
import com.example.kmptemplate.core.common.appContainer
import com.example.kmptemplate.core.domain.FavoriteRepository
import kotlinx.coroutines.flow.catch
import org.orbitmvi.orbit.OrbitContainerHost

class LibraryViewModel(private val favorites: FavoriteRepository) :
    ViewModel(),
    OrbitContainerHost<LibraryState, LibraryState, Nothing> {

    override val container = appContainer<LibraryState, Nothing>(LibraryState.Loading) { observe() }

    fun remove(stationId: String) = intent { favorites.remove(stationId) }

    // « Réessayer » : la lecture de la base s'est arrêtée sur l'erreur, on la relance.
    fun retry() = intent {
        reduce { LibraryState.Loading }
        observe()
    }

    private fun observe() = intent {
        favorites.observeFavorites()
            .catch {
                // Lecture SQLite impossible : « Réessayer », et l'erreur part vers Sentry (c'est un défaut).
                reduce { LibraryState.Error }
                throw it
            }
            .collect { reduce { LibraryState.Content(it) } }
    }
}
