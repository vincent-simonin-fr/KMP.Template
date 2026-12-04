package com.example.kmptemplate.features.music.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.kmptemplate.core.ui.LocalContentPadding

// Page vide : le contenu de l'onglet Musique viendra dans une étape suivante.
@Composable
fun MusicScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(LocalContentPadding.current))
}
