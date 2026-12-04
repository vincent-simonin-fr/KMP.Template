package com.example.kmptemplate.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import com.example.kmptemplate.core.ui.LocalContentPadding

// Contenu d'un Scaffold de app (AppNavigation sur Android, TabNavigation sur iOS), padding : sa marge.
// En haut, le contenu s'arrête sous les barres (état, haut) : modifier applique cette partie.
// En bas, il défile dessous : le bas et les côtés sont fournis aux écrans (LocalContentPadding).
@Composable
internal fun ContentUnderBottomBar(
    padding: PaddingValues,
    content: @Composable (Modifier) -> Unit
) {
    val layoutDirection = LocalLayoutDirection.current
    val bottomPadding = PaddingValues(
        start = padding.calculateStartPadding(layoutDirection),
        end = padding.calculateEndPadding(layoutDirection),
        bottom = padding.calculateBottomPadding()
    )
    CompositionLocalProvider(LocalContentPadding provides bottomPadding) {
        content(Modifier.padding(top = padding.calculateTopPadding()).consumeWindowInsets(padding))
    }
}
