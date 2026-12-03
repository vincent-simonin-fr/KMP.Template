package com.example.kmptemplate.features.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.domain.ThemeMode
import kmptemplate.core.ui.generated.resources.Res
import kmptemplate.core.ui.generated.resources.ic_arrow_back
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    SettingsContent(
        state,
        onThemeSelect = viewModel::onThemeSelected,
        onBack = onBack,
        onSendTestError = viewModel::sendTestError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsState,
    onThemeSelect: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    onSendTestError: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Réglages") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = "Retour")
                }
            }
        )
        Text(
            "Thème",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
        // selectableGroup + selectable(role = RadioButton) : toute la ligne est cliquable et annoncée comme un choix exclusif.
        Column(Modifier.selectableGroup()) {
            ThemeMode.entries.forEach { mode ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = mode == state.themeMode,
                            onClick = { onThemeSelect(mode) },
                            role = Role.RadioButton
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = mode == state.themeMode, onClick = null)
                    Text(mode.label, modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        OutlinedButton(onClick = onSendTestError, modifier = Modifier.padding(16.dp)) {
            Text("Envoyer une erreur de test")
        }
    }
}

private val ThemeMode.label: String
    get() = when (this) {
        ThemeMode.SYSTEM -> "Système"
        ThemeMode.LIGHT -> "Clair"
        ThemeMode.DARK -> "Sombre"
    }

@Preview
@Composable
private fun SettingsContentPreview() {
    SettingsContent(
        SettingsState(ThemeMode.DARK),
        onThemeSelect = {},
        onBack = {},
        onSendTestError = {}
    )
}
