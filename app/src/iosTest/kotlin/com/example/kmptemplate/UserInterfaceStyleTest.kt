package com.example.kmptemplate

import com.example.kmptemplate.core.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import platform.UIKit.UIUserInterfaceStyle

// Système rend la main au téléphone (.unspecified) ; forcer clair ou sombre figerait isSystemInDarkTheme.
class UserInterfaceStyleTest {
    @Test
    fun systemModeHandsBackToThePhone() {
        assertEquals(
            UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified,
            ThemeMode.SYSTEM.toUserInterfaceStyle()
        )
        assertEquals(
            UIUserInterfaceStyle.UIUserInterfaceStyleLight,
            ThemeMode.LIGHT.toUserInterfaceStyle()
        )
        assertEquals(
            UIUserInterfaceStyle.UIUserInterfaceStyleDark,
            ThemeMode.DARK.toUserInterfaceStyle()
        )
    }
}
