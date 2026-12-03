package com.example.appmobiletemplate

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.appmobiletemplate.navigation.AppNavigation

// Racine de l'application : thème et navigation.
@Composable
fun App() {
    MaterialTheme {
        AppNavigation()
    }
}
