package com.example.kmptemplate.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

// La palette générée doit garder l'identité de la marque : un fuchsia vif, pas un vieux rose.
class ColorSchemeTest {

    @Test
    fun lightPrimaryStaysFuchsia() {
        val (hue, saturation) = hueAndSaturation(appColorScheme(isDark = false).primary)
        assertTrue(hue in FUCHSIA_HUES, "teinte $hue")
        assertTrue(saturation >= MIN_LIGHT_SATURATION, "saturation $saturation")
    }

    @Test
    fun darkPrimaryStaysFuchsia() {
        val (hue, _) = hueAndSaturation(appColorScheme(isDark = true).primary)
        assertTrue(hue in FUCHSIA_HUES, "teinte $hue")
    }

    @Test
    fun lightAndDarkBackgroundsDiffer() {
        assertTrue(appColorScheme(isDark = false).background.luminance() > HALF)
        assertTrue(appColorScheme(isDark = true).background.luminance() < HALF)
    }

    // Teinte (0 à 360°) et saturation HSV.
    private fun hueAndSaturation(color: Color): Pair<Float, Float> {
        val maxC = max(color.red, max(color.green, color.blue))
        val delta = maxC - min(color.red, min(color.green, color.blue))
        val hue = when {
            delta == 0f -> 0f
            maxC == color.red -> 60f * (((color.green - color.blue) / delta) % 6f)
            maxC == color.green -> 60f * ((color.blue - color.red) / delta + 2f)
            else -> 60f * ((color.red - color.green) / delta + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return hue to if (maxC == 0f) 0f else delta / maxC
    }

    private companion object {
        val FUCHSIA_HUES = 310f..345f
        const val MIN_LIGHT_SATURATION = 0.6f
        const val HALF = 0.5f
    }
}
