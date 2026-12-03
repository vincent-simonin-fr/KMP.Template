package com.example.appmobiletemplate.features.live.domain

import com.example.appmobiletemplate.core.domain.Station
import kotlinx.coroutines.flow.Flow

// Ce dont l'UI a besoin, sans savoir d'où viennent les données.
// observeStations lit la base locale ; refresh la remplit depuis le réseau.
interface StationRepository {
    fun observeStations(): Flow<List<Station>>
    suspend fun refresh()
}
