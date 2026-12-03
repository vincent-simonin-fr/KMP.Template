package com.example.appmobiletemplate.core.infrastructure.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Une ligne de la table stations. Format pensé pour SQLite : les tags sont une seule chaîne ("news,talk").
@Entity(tableName = "stations")
data class StationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tags: String,
    val logoUrl: String?,
    // Ordre renvoyé par l'API (les plus votées d'abord)
    val position: Int
)
