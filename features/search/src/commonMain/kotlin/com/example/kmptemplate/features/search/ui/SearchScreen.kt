package com.example.kmptemplate.features.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.kmptemplate.core.ui.LocalContentPadding
import kmptemplate.features.search.generated.resources.Res
import kmptemplate.features.search.generated.resources.empty
import kmptemplate.features.search.generated.resources.no_result
import org.jetbrains.compose.resources.stringResource

// Coquille : pas encore de recherche réelle. Le champ de saisie est dans la barre du bas (app, natif sur iOS) :
// l'écran reçoit le texte tapé. Pas de ViewModel tant qu'il n'y a pas de logique.
@Composable
fun SearchScreen(query: String, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().padding(LocalContentPadding.current),
        contentAlignment = Alignment.Center
    ) {
        val text =
            if (query.isBlank()) {
                stringResource(Res.string.empty)
            } else {
                stringResource(Res.string.no_result, query)
            }
        Text(text)
    }
}
