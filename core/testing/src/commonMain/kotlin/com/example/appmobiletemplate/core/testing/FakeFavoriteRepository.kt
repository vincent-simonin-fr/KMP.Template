package com.example.appmobiletemplate.core.testing

import com.example.appmobiletemplate.core.domain.FavoriteRepository
import com.example.appmobiletemplate.core.domain.Station
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// Favoris en mémoire : le test lit ou prépare `favorites` directement.
class FakeFavoriteRepository(initial: List<Station> = emptyList()) : FavoriteRepository {

    val favorites = MutableStateFlow(initial)

    override fun observeFavorites(): Flow<List<Station>> = favorites

    override suspend fun add(station: Station) =
        favorites.update { list -> list.filterNot { it.id == station.id } + station }

    override suspend fun remove(stationId: String) =
        favorites.update { list -> list.filterNot { it.id == stationId } }
}
