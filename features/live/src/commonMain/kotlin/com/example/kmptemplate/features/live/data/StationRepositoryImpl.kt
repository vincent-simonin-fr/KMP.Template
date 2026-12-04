package com.example.kmptemplate.features.live.data

import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.infrastructure.database.converter.toTagList
import com.example.kmptemplate.core.infrastructure.database.dao.StationDao
import com.example.kmptemplate.core.infrastructure.database.entity.StationEntity
import com.example.kmptemplate.features.live.domain.StationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException

class StationRepositoryImpl(private val api: LiveApi, private val dao: StationDao) :
    StationRepository {

    // L'écran lit toujours la base : chaque écriture dans la table réémet la liste.
    override fun observeStations(): Flow<List<Station>> =
        dao.observeAll().map { entities -> entities.map { it.toStation() } }

    // Le réseau ne fait que remplir la base ; observeStations() verra le changement tout seul.
    override suspend fun refresh() {
        val entities = api.topStations().mapIndexed { index, dto -> dto.toEntity(position = index) }
        // Réponse vide (panne côté serveur) : on garde le cache plutôt que de le vider, et le ViewModel affiche l'erreur.
        // IOException : une erreur de chargement comme une autre, pas un défaut du code.
        if (entities.isEmpty()) throw IOException("Aucune station reçue")
        dao.replaceAll(entities)
    }
}

// Conversions : le seul endroit qui connaît les trois formats (JSON, table, modèle).
private fun StationDto.toEntity(position: Int) = StationEntity(
    id = stationuuid,
    name = name,
    tags = tags, // déjà "news,talk" : stocké tel quel
    // iOS (ATS) et Android refusent le HTTP non chiffré : on demande le même logo en HTTPS.
    logoUrl = favicon.ifBlank { null }?.replaceFirst(Regex("^http://"), "https://"),
    position = position
)

private fun StationEntity.toStation() = Station(
    id = id,
    name = name,
    tags = tags.toTagList(),
    logoUrl = logoUrl
)
