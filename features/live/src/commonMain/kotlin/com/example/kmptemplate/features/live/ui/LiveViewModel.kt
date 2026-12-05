package com.example.kmptemplate.features.live.ui

import androidx.lifecycle.ViewModel
import com.example.kmptemplate.core.common.appContainer
import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.infrastructure.network.isExpectedNetworkFailure
import com.example.kmptemplate.features.live.domain.StationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import org.orbitmvi.orbit.OrbitContainerHost

class LiveViewModel(
    private val repository: StationRepository,
    private val favorites: FavoriteRepository
) : ViewModel(),
    OrbitContainerHost<LiveState, LiveState, Nothing> {

    // Lecture de la base en cours : null ou terminée après une erreur, relancée par retry().
    private var observation: Job? = null

    override val container = appContainer<LiveState, Nothing>(LiveState.Loading) {
        observation = observe()
        load()
    }

    // L'écran suit les deux tables : combine réémet dès que l'une change (cache ou favoris).
    private fun observe() = intent {
        combine(repository.observeStations(), favorites.observeFavorites()) { stations, favs ->
            stations to favs.map { it.id }.toSet()
        }.catch {
            // Lecture SQLite impossible : la liste ne suivrait plus la base. « Réessayer », et l'erreur part
            // vers uncaughtExceptionHandler (Sentry) : c'est un défaut, pas un aléa du réseau.
            reduce { LiveState.Error }
            throw it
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

    // « Réessayer » : chargement visible, relecture de la base si elle s'est arrêtée sur une erreur, puis réseau.
    // Loading posé ici, avant les deux : une erreur de l'un ne peut pas être effacée par l'autre.
    fun retry() = intent {
        reduce { LiveState.Loading }
        if (observation?.isActive != true) observation = observe()
        load()
    }

    // Remplit la base depuis le réseau ; en cas de succès, observe() met l'écran à jour.
    fun load() = intent {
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
        // Erreur imprévue : un défaut à connaître, relancé vers uncaughtExceptionHandler (Sentry).
        if (!failure.isExpectedNetworkFailure()) throw failure
    }
}
