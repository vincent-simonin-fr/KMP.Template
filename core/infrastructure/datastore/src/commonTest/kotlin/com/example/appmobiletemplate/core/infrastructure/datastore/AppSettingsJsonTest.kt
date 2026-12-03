package com.example.appmobiletemplate.core.infrastructure.datastore

import com.example.appmobiletemplate.core.domain.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals

class AppSettingsJsonTest {

    @Test
    fun unknownThemeModeFallsBackToDefault() {
        val settings = settingsJson.decodeFromString<AppSettings>("""{"themeMode":"AUTO"}""")
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
    }

    @Test
    fun knownThemeModeIsRead() {
        val settings = settingsJson.decodeFromString<AppSettings>(
            """{"themeMode":"DARK","futureField":1}"""
        )
        assertEquals(ThemeMode.DARK, settings.themeMode)
    }
}
