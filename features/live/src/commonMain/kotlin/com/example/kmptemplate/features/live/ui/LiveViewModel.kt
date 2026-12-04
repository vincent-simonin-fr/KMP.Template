package com.example.kmptemplate.features.live.ui

import androidx.lifecycle.ViewModel
import com.example.kmptemplate.core.common.uncaughtExceptionHandler
import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.features.live.domain.StationRepository
import io.ktor.client.plugins.ResponseException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.io.IOException
import org.orbitmvi.orbit.OrbitContainerHost
import org.orbitmvi.orbit.viewmodel.orbitContainer

class LiveViewModel(
    private val repository: StationRepository,
    private val favorites: FavoriteRepository
) : ViewModel(),
    OrbitContainerHost<LiveState, LiveState, Nothing> {

    // onCreate plutôt que init : lancé au premier accès au container, et seulement à la demande en test (runOnCreate).
    override val container = orbitContainer<LiveState, Nothing>(
        LiveState.Loading,
        buildSettings = { exceptionHandler = uncaughtExceptionHandler }
    ) {
        observe()
        load()
    }

    // L'écran suit les deux tables : combine réémet dès que l'une change (cache ou favoris).
    private fun observe() = intent {
        combine(repository.observeStations(), favorites.observeFavorites()) { stations, favs ->
            stations to favs.map { it.id }.toSet()
        }.collect { (stations, favoriteIds) ->
            // Base vide au premier lancement : on reste sur Loading en attendant le réseau.
            if (stations.isNotEmpty()) reduce { LiveState.Content(stations, favoriteIds) }
        }
    }

    fun toggleFavorite(station: Station) = intent {
        val isFavorite = (state as? LiveState.Content)?.favoriteIds?.contains(station.id) == true
        if (isFavorite) favorites.remove(station.id) else favorites.add(station)
        // Pas de reduce : l'écriture dans favorites fait réémettre observe().
    }

    // Remplit la base depuis le réseau ; en cas de succès, observe() met l'écran à jour.
    fun load() = intent {
        if (state is LiveState.Error) reduce { LiveState.Loading } // « Réessayer »
        val failure = try {
            repository.refresh()
            null
        } catch (e: CancellationException) {
            throw e // annulation : jamais une erreur de chargement
        } catch (@Suppress("TooGenericExceptionCaught") e: Exception) {
            e
        } ?: return@intent
        // Quelle que soit l'erreur, l'écran propose « Réessayer » plutôt que de rester sur le chargement ;
        // hors ligne avec un cache, on garde la dernière liste.
        if (state !is LiveState.Content) reduce { LiveState.Error }
        // Attendues : réseau absent, délai dépassé ou réponse vide (IOException), HTTP 4xx / 5xx, JSON illisible.
        // Toute autre est un défaut à connaître : relancée vers uncaughtExceptionHandler (Sentry).
        val expected = failure is IOException ||
            failure is ResponseException ||
            failure is ContentConvertException
        if (!expected) throw failure
    }
}
