package com.example.kmptemplate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.example.kmptemplate.core.domain.ThemeMode
import platform.UIKit.UIApplication
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

// Doc Apple overrideUserInterfaceStyle : posé sur la fenêtre, il s'applique à toutes ses vues, barre
// d'onglets native comprise. Toutes les fenêtres des scènes connectées : la vue Compose peut ne pas être
// encore attachée à sa fenêtre au premier affichage.
@Composable
@Suppress("UnusedParameter") // darkTheme : utile à Android seulement
internal actual fun PlatformAppearance(themeMode: ThemeMode, darkTheme: Boolean) {
    SideEffect {
        val style = themeMode.toUserInterfaceStyle()
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            .forEach { it.overrideUserInterfaceStyle = style }
    }
}

// Système rend la main au téléphone ; forcer clair ou sombre figerait isSystemInDarkTheme.
internal fun ThemeMode.toUserInterfaceStyle(): UIUserInterfaceStyle = when (this) {
    ThemeMode.SYSTEM -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
    ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
    ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
}
