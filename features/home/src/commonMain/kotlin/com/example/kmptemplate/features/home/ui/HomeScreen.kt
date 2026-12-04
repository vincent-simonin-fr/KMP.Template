package com.example.kmptemplate.features.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.kmptemplate.core.ui.LocalContentPadding
import kmptemplate.features.home.generated.resources.Res
import kmptemplate.features.home.generated.resources.clicked
import kmptemplate.features.home.generated.resources.compose_multiplatform
import kmptemplate.features.home.generated.resources.greeting
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

// Écran relié au ViewModel : lit l'état et transmet les actions. L'accès aux Réglages est dans la
// barre du haut, dessinée par app.
@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    HomeContent(state, onToggle = viewModel::onToggle)
}

// Contenu sans ViewModel : n'affiche que l'état reçu et remonte les actions.
@Composable
fun HomeContent(state: HomeState, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(LocalContentPadding.current)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { onToggle() }) {
            Text(stringResource(Res.string.clicked, state.count))
        }
        AnimatedVisibility(state.showContent) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(painterResource(Res.drawable.compose_multiplatform), null)
                Text(stringResource(Res.string.greeting, state.greeting))
            }
        }
    }
}

@Preview
@Composable
private fun HomeContentPreview() {
    HomeContent(HomeState(showContent = true, greeting = "Hello, Preview"), onToggle = {})
}
