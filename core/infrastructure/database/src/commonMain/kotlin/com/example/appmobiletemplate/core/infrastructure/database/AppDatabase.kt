package com.example.appmobiletemplate.core.infrastructure.database

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.example.appmobiletemplate.core.infrastructure.database.dao.FavoriteDao
import com.example.appmobiletemplate.core.infrastructure.database.dao.StationDao
import com.example.appmobiletemplate.core.infrastructure.database.entity.FavoriteEntity
import com.example.appmobiletemplate.core.infrastructure.database.entity.StationEntity

// Base unique de l'app : toutes les entités et tous les DAO. version augmente à chaque changement de schéma.
// AutoMigration : Room compare schemas/1.json et 2.json et génère la migration (ici : création de la table favorites).
@Database(
    entities = [StationEntity::class, FavoriteEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun favoriteDao(): FavoriteDao
}

// Room (KSP) génère les actual sur chaque plateforme.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
