package com.example.appmobiletemplate.features.live.domain

// Ce dont l'UI a besoin, sans savoir d'où viennent les données (réseau aujourd'hui, Room à l'étape 7).
interface StationRepository {
    suspend fun topStations(): List<Station>
}
