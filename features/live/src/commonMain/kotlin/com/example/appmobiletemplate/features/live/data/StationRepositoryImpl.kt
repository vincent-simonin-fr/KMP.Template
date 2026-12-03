package com.example.appmobiletemplate.features.live.data

import com.example.appmobiletemplate.core.infrastructure.database.StationDao
import com.example.appmobiletemplate.core.infrastructure.database.StationEntity
import com.example.appmobiletemplate.features.live.domain.Station
import com.example.appmobiletemplate.features.live.domain.StationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StationRepositoryImpl(
    private val api: LiveApi,
    private val dao: StationDao,
) : StationRepository {

    // L'écran lit toujours la base : chaque écriture dans la table réémet la liste.
    override fun observeStations(): Flow<List<Station>> =
        dao.observeAll().map { entities -> entities.map { it.toStation() } }

    // Le réseau ne fait que remplir la base ; observeStations() verra le changement tout seul.
    override suspend fun refresh() {
        val entities = api.topStations().mapIndexed { index, dto -> dto.toEntity(position = index) }
        dao.replaceAll(entities)
    }
}

// Conversions : le seul endroit qui connaît les trois formats (JSON, table, modèle).
private fun StationDto.toEntity(position: Int) = StationEntity(
    id = stationuuid,
    name = name,
    tags = tags, // déjà "news,talk" : stocké tel quel
    logoUrl = favicon.ifBlank { null },
    position = position,
)

private fun StationEntity.toStation() = Station(
    id = id,
    name = name,
    tags = tags.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    logoUrl = logoUrl,
)
