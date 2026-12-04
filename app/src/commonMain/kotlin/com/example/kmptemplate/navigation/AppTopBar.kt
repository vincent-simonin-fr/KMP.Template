package com.example.kmptemplate.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_arrow_back
import kmptemplate.core.ui.generated.resources.ic_settings
import org.jetbrains.compose.resources.painterResource

// Barre du haut Material (Android) dessinée d'après TopBar ; rien si l'écran n'en a pas.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppTopBar(bar: TopBar?, modifier: Modifier = Modifier) {
    if (bar == null) return
    TopAppBar(
        title = { bar.title?.let { Text(it) } },
        modifier = modifier,
        navigationIcon = {
            bar.back?.let {
                IconButton(onClick = it.onClick) {
                    Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = it.label)
                }
            }
        },
        actions = {
            bar.settings?.let {
                IconButton(onClick = it.onClick) {
                    Icon(painterResource(Res.drawable.ic_settings), contentDescription = it.label)
                }
            }
        }
    )
}
