package com.example.kmptemplate

import androidx.compose.runtime.Composable
import com.example.kmptemplate.core.domain.ThemeMode

// Applique le thème de l'app à ce que la plateforme dessine hors de Compose : icônes des barres système
// sur Android, fenêtre (barre d'onglets native comprise) sur iOS. themeMode : iOS doit rendre la main
// au téléphone en mode Système ; darkTheme : le thème effectif.
@Composable
internal expect fun PlatformAppearance(themeMode: ThemeMode, darkTheme: Boolean)
