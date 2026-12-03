package com.example.appmobiletemplate.core.domain

import kotlinx.coroutines.flow.Flow

// Réglages de l'app : lus par app (thème appliqué), modifiés depuis l'écran Réglages.
interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
