package com.example.appmobiletemplate.features.live.data

import com.example.appmobiletemplate.features.live.domain.Station
import com.example.appmobiletemplate.features.live.domain.StationRepository

class StationRepositoryImpl(private val api: LiveApi) : StationRepository {

    override suspend fun topStations(): List<Station> =
        api.topStations().map { it.toStation() }
}

// Conversion DTO → modèle : le seul endroit qui connaît les deux formats.
private fun StationDto.toStation() = Station(
    id = stationuuid,
    name = name,
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    logoUrl = favicon.ifBlank { null },
)
