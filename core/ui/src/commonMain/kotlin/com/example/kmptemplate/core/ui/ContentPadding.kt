package com.example.kmptemplate.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.compositionLocalOf

// Marge du bas et des côtés (barre du bas et zones système comprises), fournie par app (Scaffold)
// à tous les écrans ; le haut est déjà appliqué par app. Liste : contentPadding (le contenu défile
// sous la barre du bas, la dernière ligne reste visible) ; écran fixe : padding.
val LocalContentPadding = compositionLocalOf { PaddingValues() }
