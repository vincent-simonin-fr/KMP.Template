package com.example.kmptemplate.features.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.ui.LocalContentPadding
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_search
import kmptemplate.features.search.generated.resources.Res as SearchRes
import kmptemplate.features.search.generated.resources.empty
import kmptemplate.features.search.generated.resources.hint
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

// Coquille : champ de saisie et état vide, sans recherche réelle (étape suivante).
// Pas de ViewModel tant qu'il n'y a pas de logique : le texte saisi est un état d'élément d'interface,
// gardé par rememberTextFieldState (survit à la rotation).
@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(LocalContentPadding.current)) {
        OutlinedTextField(
            state = rememberTextFieldState(),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text(stringResource(SearchRes.string.hint)) },
            leadingIcon = {
                Icon(painterResource(Res.drawable.ic_search), contentDescription = null)
            },
            lineLimits = TextFieldLineLimits.SingleLine
        )
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(SearchRes.string.empty))
        }
    }
}
