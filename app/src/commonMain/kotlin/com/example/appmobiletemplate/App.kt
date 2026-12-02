package com.example.appmobiletemplate

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.appmobiletemplate.features.home.ui.HomeScreen

// Racine de l'application : thème et écran affiché (la navigation arrivera à l'étape 4).
@Composable
@Preview
fun App() {
    MaterialTheme {
        HomeScreen()
    }
}
