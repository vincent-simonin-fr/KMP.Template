package com.example.kmptemplate

import androidx.compose.runtime.Composable

// Icônes des barres système (heure, batterie, navigation) lisibles sur le thème de l'app, et non sur celui du téléphone.
@Composable
internal expect fun SystemBarsStyle(darkTheme: Boolean)
