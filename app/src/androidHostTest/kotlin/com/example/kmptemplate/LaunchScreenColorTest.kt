package com.example.kmptemplate

import java.io.File
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// L'écran de lancement iOS (Info.plist UILaunchScreen › UIColorName) s'affiche avant tout code, puis
// le splash animé prend le relais sur le fond du logo : branding/generate.sh recopie ce fond dans le
// catalogue Xcode, ce test vérifie qu'ils restent égaux.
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
    fun launchBackgroundIsLogoBackgroundInLightAndDark() {
        val logo = File("../branding/logo.svg").readText()
        val logoBackground = Regex("""id="background"[^>]*fill="#([0-9a-fA-F]{6})"""")
            .find(logo)!!
            .groupValues[1]
            .uppercase()
        val components = Regex(""""components"\s*:\s*\{([^}]*)\}""")
            .findAll(File(iosApp, COLORSET).readText())
            .map { it.groupValues[1].toHex() }
            .toList()

        // Une seule couleur (pas de variante sombre) : le splash animé part du même noir dans les deux thèmes.
        assertEquals(listOf(logoBackground), components)
    }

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
