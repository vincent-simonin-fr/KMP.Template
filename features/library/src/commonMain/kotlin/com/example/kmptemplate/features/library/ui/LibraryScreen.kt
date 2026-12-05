package com.example.kmptemplate.features.library.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.ui.ErrorWithRetry
import com.example.kmptemplate.core.ui.LocalContentPadding
import com.example.kmptemplate.core.ui.StationListItem
import kmptemplate.features.library.generated.resources.Res
import kmptemplate.features.library.generated.resources.empty
import kmptemplate.features.library.generated.resources.load_error
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun LibraryScreen(viewModel: LibraryViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    LibraryContent(state, onRemove = viewModel::remove, onRetry = viewModel::retry)
}

@Composable
fun LibraryContent(
    state: LibraryState,
    onRemove: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        // Pas encore lu : écran vide quelques millisecondes.
        LibraryState.Loading -> Unit

        LibraryState.Error ->
            ErrorWithRetry(stringResource(Res.string.load_error), onRetry, modifier)

        is LibraryState.Content -> Favorites(state.favorites, onRemove, modifier)
    }
}

@Composable
private fun Favorites(
    favorites: List<Station>,
    onRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val padding = LocalContentPadding.current
    if (favorites.isEmpty()) {
        Box(modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text(stringResource(Res.string.empty))
        }
        return
    }
    LazyColumn(modifier.fillMaxSize(), contentPadding = padding) {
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
        LibraryState.Content(
            listOf(Station("1", "France Inter", tags = listOf("news"), logoUrl = null))
        ),
        onRemove = {},
        onRetry = {}
    )
}
