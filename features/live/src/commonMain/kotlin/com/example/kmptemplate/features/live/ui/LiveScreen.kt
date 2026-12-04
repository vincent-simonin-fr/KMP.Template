package com.example.kmptemplate.features.live.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.kmptemplate.core.domain.Station
import com.example.kmptemplate.core.ui.LocalContentPadding
import com.example.kmptemplate.core.ui.StationListItem
import kmptemplate.features.live.generated.resources.Res
import kmptemplate.features.live.generated.resources.load_error
import kmptemplate.features.live.generated.resources.retry
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun LiveScreen(viewModel: LiveViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    LiveContent(state, onRetry = viewModel::load, onToggleFavorite = viewModel::toggleFavorite)
}

@Composable
fun LiveContent(
    state: LiveState,
    onRetry: () -> Unit,
    onToggleFavorite: (Station) -> Unit,
    modifier: Modifier = Modifier
) {
    val padding = LocalContentPadding.current
    when (state) {
        LiveState.Loading -> Box(
            modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        LiveState.Error -> Column(
            modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(Res.string.load_error))
            Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
        }

        is LiveState.Content -> LazyColumn(modifier.fillMaxSize(), contentPadding = padding) {
            items(state.stations, key = { it.id }) { station ->
                StationListItem(
                    name = station.name,
                    tags = station.tags,
                    logoUrl = station.logoUrl,
                    isFavorite = station.id in state.favoriteIds,
                    onToggleFavorite = { onToggleFavorite(station) }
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
                Station("2", "FIP", tags = emptyList(), logoUrl = null)
            ),
            favoriteIds = setOf("1")
        ),
        onRetry = {},
        onToggleFavorite = {}
    )
}
