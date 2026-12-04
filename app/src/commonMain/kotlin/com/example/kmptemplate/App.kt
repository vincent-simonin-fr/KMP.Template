package com.example.kmptemplate

import androidx.compose.runtime.Composable
import com.example.kmptemplate.navigation.AppNavigation

// Racine de l'app Android : thème (AppRoot) et navigation avec barre du bas.
@Composable
fun App() {
    AppRoot { AppNavigation() }
}
