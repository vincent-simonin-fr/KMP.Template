package com.example.appmobiletemplate

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.appmobiletemplate.core.infrastructure.database.databaseModule
import com.example.appmobiletemplate.core.infrastructure.network.networkModule
import com.example.appmobiletemplate.features.home.di.homeModule
import com.example.appmobiletemplate.features.live.di.liveModule
import com.example.appmobiletemplate.navigation.AppNavigation
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration

// Racine de l'application : conteneur Koin (modules de chaque feature), thème et navigation.
@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration { modules(networkModule, databaseModule, homeModule, liveModule) }) {
        MaterialTheme {
            AppNavigation()
        }
    }
}
