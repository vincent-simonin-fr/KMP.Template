package com.example.appmobiletemplate.core.infrastructure.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

// Base unique de l'app : toutes les entités et tous les DAO. version augmente à chaque changement de schéma.
@Database(entities = [StationEntity::class], version = 1)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
}

// Room (KSP) génère les actual sur chaque plateforme.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
