package com.example.appmobiletemplate.features.live.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import appmobiletemplate.core.ui.designsystem.generated.resources.Res
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_favorite
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_favorite_filled
import com.example.appmobiletemplate.core.domain.Station
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun LiveScreen(viewModel: LiveViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    LiveContent(state, onRetry = viewModel::load, onToggleFavorite = viewModel::toggleFavorite)
}

@Composable
fun LiveContent(state: LiveState, onRetry: () -> Unit, onToggleFavorite: (Station) -> Unit) {
    when (state) {
        LiveState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is LiveState.Error -> Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Impossible de charger les stations : ${state.message}")
            Button(onClick = onRetry) { Text("Réessayer") }
        }
        is LiveState.Content -> LazyColumn(Modifier.fillMaxSize()) {
            items(state.stations, key = { it.id }) { station ->
                ListItem(
                    headlineContent = { Text(station.name) },
                    // Télécharge et met en cache le logo ; rien n'est affiché si l'URL est absente ou en erreur.
                    leadingContent = {
                        AsyncImage(
                            model = station.logoUrl,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                        )
                    },
                    supportingContent = if (station.tags.isEmpty()) null
                        else { { Text(station.tags.joinToString(", ")) } },
                    trailingContent = {
                        val isFavorite = station.id in state.favoriteIds
                        IconButton(onClick = { onToggleFavorite(station) }) {
                            Icon(
                                painterResource(if (isFavorite) Res.drawable.ic_favorite_filled else Res.drawable.ic_favorite),
                                contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris",
                            )
                        }
                    },
                )
                HorizontalDivider()
            }
        }
    }
}

@Preview
@Composable
private fun LiveContentPreview() {
    LiveContent(
        LiveState.Content(
            listOf(
                Station("1", "France Inter", tags = listOf("news", "talk"), logoUrl = null),
                Station("2", "FIP", tags = emptyList(), logoUrl = null),
            ),
            favoriteIds = setOf("1"),
        ),
        onRetry = {},
        onToggleFavorite = {},
    )
}
