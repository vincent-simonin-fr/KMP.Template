package com.example.appmobiletemplate.features.settings.ui

import com.example.appmobiletemplate.core.domain.ThemeMode
import com.example.appmobiletemplate.core.testing.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.orbitmvi.orbit.test.test
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsViewModelTest {

    @Test
    fun showsStoredTheme() = runTest {
        SettingsViewModel(FakeSettingsRepository(ThemeMode.DARK)).test(this) {
            runOnCreate()
            expectState(SettingsState(ThemeMode.DARK))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun selectingAThemeSavesIt() = runTest {
        val settings = FakeSettingsRepository()
        SettingsViewModel(settings).test(this) {
            containerHost.onThemeSelected(ThemeMode.LIGHT).join()
            assertEquals(ThemeMode.LIGHT, settings.current.value)
        }
    }
}
