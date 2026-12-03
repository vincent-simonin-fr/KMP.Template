package com.example.kmptemplate.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// Thème de l'app : couleurs de la marque (clair ou sombre) et typographie. Seul point d'entrée du thème pour les racines Compose.
@Composable
fun AppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        // remember : la palette n'est recalculée que si le mode change.
        colorScheme = remember(darkTheme) { appColorScheme(darkTheme) },
        typography = appTypography(),
        content = content
    )
}
