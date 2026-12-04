package com.example.kmptemplate.core.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.favorite_add
import kmptemplate.core.ui.generated.resources.favorite_remove
import kmptemplate.core.ui.generated.resources.ic_favorite
import kmptemplate.core.ui.generated.resources.ic_favorite_filled
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Ligne d'une station (logo, nom, tags, cœur), partagée par Direct et Bibliothèque.
// Paramètres simples plutôt que Station : le design system ne dépend pas du domaine.
@Composable
fun StationListItem(
    name: String,
    tags: List<String>,
    logoUrl: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteIcon = if (isFavorite) Res.drawable.ic_favorite_filled else Res.drawable.ic_favorite
    val favoriteLabel =
        stringResource(if (isFavorite) Res.string.favorite_remove else Res.string.favorite_add)
    ListItem(
        modifier = modifier,
        headlineContent = { Text(name) },
        // Télécharge et met en cache le logo ; rien n'est affiché si l'URL est absente ou en erreur.
        leadingContent = {
            AsyncImage(model = logoUrl, contentDescription = null, modifier = Modifier.size(40.dp))
        },
        supportingContent = if (tags.isEmpty()) {
            null
        } else {
            { Text(tags.joinToString(", ")) }
        },
        trailingContent = {
            IconButton(onClick = onToggleFavorite) {
                Icon(painterResource(favoriteIcon), contentDescription = favoriteLabel)
            }
        }
    )
}

@Preview
@Composable
private fun StationListItemPreview() {
    StationListItem(
        "France Inter",
        listOf("news", "talk"),
        logoUrl = null,
        isFavorite = true,
        onToggleFavorite = {}
    )
}
