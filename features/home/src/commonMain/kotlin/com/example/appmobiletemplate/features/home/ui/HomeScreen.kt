package com.example.appmobiletemplate.features.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import org.jetbrains.compose.resources.painterResource
import org.orbitmvi.orbit.compose.collectAsState

import appmobiletemplate.features.home.generated.resources.Res
import appmobiletemplate.features.home.generated.resources.compose_multiplatform

// Écran relié au ViewModel : lit l'état et transmet les actions.
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel { HomeViewModel() }) {
    val state by viewModel.collectAsState()
    HomeContent(state, onToggle = viewModel::onToggle)
}

// Contenu sans ViewModel : n'affiche que l'état reçu et remonte les actions.
@Composable
fun HomeContent(state: HomeState, onToggle: () -> Unit) {
    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.primaryContainer)
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Button(onClick = { onToggle() }) {
            Text("Clicked ${state.count} times")
        }
        AnimatedVisibility(state.showContent) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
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
    HomeContent(HomeState(showContent = true, greeting = "Hello, Preview"), onToggle = {})
}
