package com.example.kmptemplate.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.plus_jakarta_sans_bold
import kmptemplate.core.ui.generated.resources.plus_jakarta_sans_extrabold
import kmptemplate.core.ui.generated.resources.plus_jakarta_sans_medium
import kmptemplate.core.ui.generated.resources.plus_jakarta_sans_regular
import kmptemplate.core.ui.generated.resources.plus_jakarta_sans_semibold
import org.jetbrains.compose.resources.Font

// Typographie Material 3 entièrement en Plus Jakarta Sans (licence OFL : files/licenses).
// Composable : Font() des ressources Compose charge le fichier depuis le module.
@Composable
fun appTypography(): Typography {
    val family = FontFamily(
        Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.plus_jakarta_sans_bold, FontWeight.Bold),
        Font(Res.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
    )

    // Grands titres en ExtraBold, titres en SemiBold ; corps et libellés gardent les graisses Material.
    fun TextStyle.heading() = copy(fontFamily = family, fontWeight = FontWeight.ExtraBold)
    fun TextStyle.title() = copy(fontFamily = family, fontWeight = FontWeight.SemiBold)
    fun TextStyle.text() = copy(fontFamily = family)
    // Forme de la doc Compose Multiplatform (Fonts) : copy() des styles Material. Base Typography() : AppTheme est le thème racine.
    return with(Typography()) {
        copy(
            displayLarge = displayLarge.heading(),
            displayMedium = displayMedium.heading(),
            displaySmall = displaySmall.heading(),
            headlineLarge = headlineLarge.heading(),
            headlineMedium = headlineMedium.heading(),
            headlineSmall = headlineSmall.heading(),
            titleLarge = titleLarge.title(),
            titleMedium = titleMedium.title(),
            titleSmall = titleSmall.title(),
            bodyLarge = bodyLarge.text(),
            bodyMedium = bodyMedium.text(),
            bodySmall = bodySmall.text(),
            labelLarge = labelLarge.text(),
            labelMedium = labelMedium.text(),
            labelSmall = labelSmall.text()
        )
    }
}
