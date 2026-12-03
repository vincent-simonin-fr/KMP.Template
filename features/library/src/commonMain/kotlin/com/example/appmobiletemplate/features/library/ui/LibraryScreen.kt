package com.example.appmobiletemplate.features.library.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import appmobiletemplate.core.ui.designsystem.generated.resources.Res
import appmobiletemplate.core.ui.designsystem.generated.resources.ic_favorite_filled
import com.example.appmobiletemplate.core.domain.Station
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun LibraryScreen(viewModel: LibraryViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    LibraryContent(state, onRemove = viewModel::remove)
}

@Composable
fun LibraryContent(state: LibraryState, onRemove: (String) -> Unit) {
    if (state.favorites.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aucun favori : ajoutez-en depuis Direct")
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(state.favorites, key = { it.id }) { station ->
            ListItem(
                headlineContent = { Text(station.name) },
                supportingContent = if (station.tags.isEmpty()) null
                    else { { Text(station.tags.joinToString(", ")) } },
                trailingContent = {
                    IconButton(onClick = { onRemove(station.id) }) {
                        Icon(painterResource(Res.drawable.ic_favorite_filled), contentDescription = "Retirer des favoris")
                    }
                },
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
        onRemove = {},
    )
}
