package com.example.appmobiletemplate.core.infrastructure.repository

import com.example.appmobiletemplate.core.domain.FavoriteRepository
import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.core.infrastructure.database.dao.FavoriteDao
import com.example.appmobiletemplate.core.infrastructure.database.entity.FavoriteEntity
import com.example.appmobiletemplate.core.infrastructure.database.converter.toTagList
import com.example.appmobiletemplate.core.infrastructure.database.converter.toTagsColumn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(private val dao: FavoriteDao) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Station>> =
        dao.observeAll().map { entities -> entities.map { it.toStation() } }

    override suspend fun add(station: Station) = dao.upsert(station.toEntity())

    override suspend fun remove(stationId: String) = dao.delete(stationId)
}

private fun Station.toEntity() = FavoriteEntity(
    id = id,
    name = name,
    tags = tags.toTagsColumn(),
    logoUrl = logoUrl,
)

private fun FavoriteEntity.toStation() = Station(
    id = id,
    name = name,
    tags = tags.toTagList(),
    logoUrl = logoUrl,
)
