package com.example.appmobiletemplate.core.infrastructure.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.appmobiletemplate.core.infrastructure.database.entity.StationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {

    // Flow : réémet la liste à chaque modification de la table.
    @Query("SELECT * FROM stations ORDER BY position")
    fun observeAll(): Flow<List<StationEntity>>

    @Query("DELETE FROM stations")
    suspend fun deleteAll()

    @Insert
    suspend fun insertAll(stations: List<StationEntity>)

    // Remplace tout le contenu en une transaction : l'écran ne voit jamais la table vide.
    @Transaction
    suspend fun replaceAll(stations: List<StationEntity>) {
        deleteAll()
        insertAll(stations)
    }
}
