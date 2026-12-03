package com.example.appmobiletemplate.features.library.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Page vide pour l'instant : la bibliothèque arrivera avec les données (étape 6).
@Composable
fun LibraryScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Bibliothèque")
    }
}
