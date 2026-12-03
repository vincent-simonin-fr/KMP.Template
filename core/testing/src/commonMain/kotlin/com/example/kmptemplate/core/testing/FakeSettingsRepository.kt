package com.example.kmptemplate.core.testing

import com.example.kmptemplate.core.domain.SettingsRepository
import com.example.kmptemplate.core.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Réglages en mémoire : le test lit ou prépare `current` directement.
class FakeSettingsRepository(initial: ThemeMode = ThemeMode.SYSTEM) : SettingsRepository {

    val current = MutableStateFlow(initial)

    override val themeMode: Flow<ThemeMode> = current

    override suspend fun setThemeMode(mode: ThemeMode) {
        current.value = mode
    }
}
