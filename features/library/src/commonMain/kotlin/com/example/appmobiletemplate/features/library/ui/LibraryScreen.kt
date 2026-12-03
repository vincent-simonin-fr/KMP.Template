package com.example.appmobiletemplate.features.library.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.appmobiletemplate.core.domain.Station
import com.example.appmobiletemplate.core.ui.StationListItem
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun LibraryScreen(viewModel: LibraryViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    LibraryContent(state, onRemove = viewModel::remove)
}

@Composable
fun LibraryContent(state: LibraryState, onRemove: (String) -> Unit, modifier: Modifier = Modifier) {
    val favorites = state.favorites ?: return // pas encore lu : écran vide quelques millisecondes
    if (favorites.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aucun favori : ajoutez-en depuis Direct")
        }
        return
    }
    LazyColumn(modifier.fillMaxSize()) {
        items(favorites, key = { it.id }) { station ->
            StationListItem(
                name = station.name,
                tags = station.tags,
                logoUrl = station.logoUrl,
                isFavorite = true,
                onToggleFavorite = { onRemove(station.id) }
            )
            HorizontalDivider()
        }
    }
}

@Preview
@Composable
private fun LibraryContentPreview() {
    LibraryContent(
        LibraryState(listOf(Station("1", "France Inter", tags = listOf("news"), logoUrl = null))),
        onRemove = {}
    )
}
