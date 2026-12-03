package com.example.kmptemplate.core.ui.theme

import androidx.compose.material3.ColorScheme
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec

// Palette Material 3 générée depuis la couleur de la marque. Non composable : réutilisable hors Compose (pont iOS).
fun appColorScheme(isDark: Boolean): ColorScheme = dynamicColorScheme(
    seedColor = Brand.seedColor,
    isDark = isDark,
    // Vibrant : couleur principale à saturation maximale, fuchsia vif. TonalSpot (par défaut) la désature en vieux rose.
    style = PaletteStyle.Vibrant,
    // Règles de couleur Material 3 Expressive ; le défaut de MaterialKolor 5.0.1 est SPEC_2021.
    specVersion = ColorSpec.SpecVersion.SPEC_2025
)
