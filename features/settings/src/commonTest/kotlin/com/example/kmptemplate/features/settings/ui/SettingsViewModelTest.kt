package com.example.kmptemplate.features.settings.ui

import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.testing.FakeSettingsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.orbitmvi.orbit.test.testWithInternalState

class SettingsViewModelTest {

    @Test
    fun showsStoredTheme() = runTest {
        SettingsViewModel(FakeSettingsRepository(ThemeMode.DARK)).testWithInternalState(this) {
            runOnCreate()
            expectInternalState(SettingsState(ThemeMode.DARK))
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun selectingAThemeSavesIt() = runTest {
        val settings = FakeSettingsRepository()
        SettingsViewModel(settings).testWithInternalState(this) {
            containerHost.onThemeSelected(ThemeMode.LIGHT).join()
            assertEquals(ThemeMode.LIGHT, settings.current.value)
        }
    }
}
