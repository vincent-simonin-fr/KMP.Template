package com.example.kmptemplate.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.retry
import org.jetbrains.compose.resources.stringResource

// Écran d'erreur de chargement, partagé par les features qui lisent des données (Directs, Bibliothèque) :
// jamais de chargement sans fin, toujours « Réessayer ». message : déjà traduit, propre à la feature.
@Composable
fun ErrorWithRetry(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(LocalContentPadding.current),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message)
        Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
    }
}
