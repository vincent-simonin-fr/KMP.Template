package com.example.kmptemplate

import androidx.compose.ui.graphics.Color
import com.example.kmptemplate.core.ui.theme.appColorScheme
import java.io.File
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// L'écran de lancement iOS (Info.plist UILaunchScreen › UIColorName) s'affiche avant tout code :
// sa couleur est recopiée dans le catalogue Xcode. Ce test la garde alignée sur le fond de la
// palette si Brand.seedColor change.
class LaunchScreenColorTest {
    private val iosApp = File("../iosApp/iosApp")

    @Test
    fun infoPlistUsesLaunchBackgroundColor() {
        val plist = File(iosApp, "Info.plist").readText()
        val launchScreen = Regex(
            """<key>UILaunchScreen</key>\s*<dict>\s*""" +
                """<key>UIColorName</key>\s*<string>LaunchBackground</string>"""
        )

        assertTrue(launchScreen.containsMatchIn(plist), "UILaunchScreen › UIColorName attendu")
    }

    @Test
    fun launchBackgroundMatchesPaletteInLightAndDark() {
        val json = File(iosApp, COLORSET).readText()
        val components = Regex(""""components"\s*:\s*\{([^}]*)\}""")
            .findAll(json)
            .map { it.groupValues[1] }
            .toList()
        val darkMarker = json.indexOf(""""value" : "dark"""")
        val firstComponents = json.indexOf(""""components"""")
        val secondComponents = json.indexOf(""""components"""", firstComponents + 1)

        assertEquals(2, components.size, "Variantes attendues : claire puis sombre")
        assertTrue(darkMarker in 0 until secondComponents, "La seconde doit être la sombre")
        assertEquals(appColorScheme(isDark = false).background.toHex(), components[0].toHex())
        assertEquals(appColorScheme(isDark = true).background.toHex(), components[1].toHex())
    }

    private fun Color.toHex() = listOf(red, green, blue).joinToString("") { it.toByteHex() }

    // Xcode écrit les composantes en hexadécimal ("0xF8") ou en décimal ("0.973") selon la saisie.
    private fun String.toHex() = listOf("red", "green", "blue").joinToString("") { name ->
        val raw = Regex(""""$name"\s*:\s*"([^"]+)"""").find(this)!!.groupValues[1]
        if (raw.startsWith("0x")) raw.drop(2).uppercase() else raw.toFloat().toByteHex()
    }

    private fun Float.toByteHex() = "%02X".format((this * MAX_CHANNEL).roundToInt())

    private companion object {
        const val COLORSET = "Assets.xcassets/LaunchBackground.colorset/Contents.json"
        const val MAX_CHANNEL = 255
    }
}
