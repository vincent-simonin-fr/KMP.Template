package com.example.kmptemplate.features.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kmptemplate.core.domain.ThemeMode
import com.example.kmptemplate.core.ui.LocalContentPadding
import kmptemplate.features.settings.generated.resources.Res
import kmptemplate.features.settings.generated.resources.send_test_error
import kmptemplate.features.settings.generated.resources.theme
import kmptemplate.features.settings.generated.resources.theme_dark
import kmptemplate.features.settings.generated.resources.theme_light
import kmptemplate.features.settings.generated.resources.theme_system
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.orbitmvi.orbit.compose.collectAsState

// Titre et retour : barre du haut, dessinée par app.
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.collectAsState()
    SettingsContent(
        state,
        onThemeSelect = viewModel::onThemeSelected,
        onSendTestError = viewModel::sendTestError
    )
}

@Composable
fun SettingsContent(
    state: SettingsState,
    onThemeSelect: (ThemeMode) -> Unit,
    onSendTestError: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(LocalContentPadding.current)) {
        Text(
            stringResource(Res.string.theme),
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
                    Text(stringResource(mode.label), modifier = Modifier.padding(start = 16.dp))
                }
            }
        }
        if (state.canSendTestError) {
            OutlinedButton(onClick = onSendTestError, modifier = Modifier.padding(16.dp)) {
                Text(stringResource(Res.string.send_test_error))
            }
        }
    }
}

private val ThemeMode.label: StringResource
    get() = when (this) {
        ThemeMode.SYSTEM -> Res.string.theme_system
        ThemeMode.LIGHT -> Res.string.theme_light
        ThemeMode.DARK -> Res.string.theme_dark
    }

@Preview
@Composable
private fun SettingsContentPreview() {
    SettingsContent(
        SettingsState(ThemeMode.DARK, canSendTestError = true),
        onThemeSelect = {},
        onSendTestError = {}
    )
}
