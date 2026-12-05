package com.example.kmptemplate.core.infrastructure.repository

import androidx.datastore.core.DataStore
import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.infrastructure.datastore.AppSettings
import com.example.kmptemplate.core.infrastructure.datastore.settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(private val dataStore: DataStore<AppSettings>) : SettingsRepository {

    override val themeMode: Flow<ThemeMode> = dataStore.settings.map { it.themeMode }

    // updateData : lecture + écriture atomiques, on ne modifie que le champ concerné.
    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.updateData { it.copy(themeMode = mode) }
    }
}
