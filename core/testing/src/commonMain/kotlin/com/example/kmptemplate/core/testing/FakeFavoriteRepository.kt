package com.example.kmptemplate.core.testing

import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.Station
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update

// Favoris en mémoire : le test lit ou prépare `favorites` directement.
class FakeFavoriteRepository(initial: List<Station> = emptyList()) : FavoriteRepository {

    val favorites = MutableStateFlow(initial)

    // Erreur de lecture de la base (SQLite) levée à chaque nouvelle observation tant qu'elle est posée.
    var readFailure: Throwable? = null

    override fun observeFavorites(): Flow<List<Station>> =
        favorites.onStart { readFailure?.let { throw it } }

    override suspend fun add(station: Station) =
        favorites.update { list -> list.filterNot { it.id == station.id } + station }

    override suspend fun remove(stationId: String) =
        favorites.update { list -> list.filterNot { it.id == stationId } }
}
