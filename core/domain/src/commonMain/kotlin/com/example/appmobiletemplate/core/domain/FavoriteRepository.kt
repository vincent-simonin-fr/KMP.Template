package com.example.appmobiletemplate.core.domain

import kotlinx.coroutines.flow.Flow

// Favoris de l'utilisateur : lus par Bibliothèque, modifiés depuis Direct.
interface FavoriteRepository {
    fun observeFavorites(): Flow<List<Station>>
    suspend fun add(station: Station)
    suspend fun remove(stationId: String)
}
