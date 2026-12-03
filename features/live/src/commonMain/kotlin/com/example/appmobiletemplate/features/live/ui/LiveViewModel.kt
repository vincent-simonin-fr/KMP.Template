package com.example.appmobiletemplate.features.live.ui

import androidx.lifecycle.ViewModel
import com.example.appmobiletemplate.core.common.uncaughtExceptionHandler
import com.example.appmobiletemplate.core.domain.FavoriteRepository
import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.features.live.domain.StationRepository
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
        // Erreurs de chargement attendues → écran d'erreur ; toute autre exception va à uncaughtExceptionHandler.
        val failure = try {
            repository.refresh()
            null
        } catch (e: CancellationException) {
            // Hérite d'IllegalStateException : à relancer avant, sinon l'annulation passerait pour une erreur.
            throw e
        } catch (e: IOException) {
            e // réseau absent, délai dépassé
        } catch (e: ResponseException) {
            e // HTTP 4xx / 5xx (expectSuccess)
        } catch (e: ContentConvertException) {
            e // JSON illisible
        } catch (e: IllegalStateException) {
            e // réponse vide (error() du repository)
        }
        // Hors ligne avec un cache : on garde la dernière liste plutôt qu'un écran d'erreur.
        if (failure != null && state !is LiveState.Content) {
            reduce { LiveState.Error(failure.message ?: "Erreur réseau") }
        }
    }
}
