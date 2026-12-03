package com.example.appmobiletemplate.core.infrastructure.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Table séparée du cache stations : refresh() peut vider le cache sans perdre les favoris,
// et un favori reste même s'il sort du top 30.
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tags: String,
    val logoUrl: String?,
)
