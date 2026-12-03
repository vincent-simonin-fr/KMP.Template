package com.example.appmobiletemplate.features.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import appmobiletemplate.core.ui.generated.resources.Res as DesignRes
import appmobiletemplate.core.ui.generated.resources.ic_settings
import appmobiletemplate.features.home.generated.resources.Res
import appmobiletemplate.features.home.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

// Écran relié au ViewModel : lit l'état et transmet les actions.
@Composable
fun HomeScreen(onOpenSettings: () -> Unit, viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    HomeContent(state, onToggle = viewModel::onToggle, onOpenSettings = onOpenSettings)
}

// Contenu sans ViewModel : n'affiche que l'état reçu et remonte les actions.
@Composable
fun HomeContent(
    state: HomeState,
    onToggle: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onOpenSettings) {
                Icon(
                    painterResource(DesignRes.drawable.ic_settings),
                    contentDescription = "Réglages"
                )
            }
        }
        Button(onClick = { onToggle() }) {
            Text("Clicked ${state.count} times")
        }
        AnimatedVisibility(state.showContent) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painterResource(Res.drawable.compose_multiplatform), null)
                Text("Compose: ${state.greeting}")
            }
        }
    }
}

@Preview
@Composable
private fun HomeContentPreview() {
    HomeContent(
        HomeState(showContent = true, greeting = "Hello, Preview"),
        onToggle = {},
        onOpenSettings = {}
    )
}
