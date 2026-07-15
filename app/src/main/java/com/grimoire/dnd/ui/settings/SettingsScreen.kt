package com.grimoire.dnd.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grimoire.dnd.R
import com.grimoire.dnd.domain.model.ThemeMode

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val themeMode by viewModel.themeMode.collectAsState()
    SettingsScreen(
        themeMode = themeMode,
        onBack = onBack,
        onThemeModeChange = viewModel::setThemeMode,
        onResetLocalData = viewModel::resetLocalData
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    onBack: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onResetLocalData: () -> Unit
) {
    var showResetConfirmation by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleLarge)
            ThemeOptionRow(ThemeMode.SYSTEM, stringResource(R.string.settings_theme_system), themeMode, onThemeModeChange)
            ThemeOptionRow(ThemeMode.LIGHT, stringResource(R.string.settings_theme_light), themeMode, onThemeModeChange)
            ThemeOptionRow(ThemeMode.DARK, stringResource(R.string.settings_theme_dark), themeMode, onThemeModeChange)

            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

            Text(stringResource(R.string.settings_reset_data), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.settings_reset_data_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )
            OutlinedButton(onClick = { showResetConfirmation = true }) {
                Text(stringResource(R.string.settings_reset_data))
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

            Text(stringResource(R.string.settings_sources_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.settings_sources_body),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text(stringResource(R.string.settings_reset_data)) },
            text = { Text(stringResource(R.string.settings_reset_data_description)) },
            confirmButton = {
                TextButton(onClick = {
                    onResetLocalData()
                    showResetConfirmation = false
                }) {
                    Text(stringResource(R.string.settings_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) {
                    Text(stringResource(R.string.settings_cancel))
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionRow(
    mode: ThemeMode,
    label: String,
    selectedMode: ThemeMode,
    onSelect: (ThemeMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = mode == selectedMode, onClick = { onSelect(mode) })
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = mode == selectedMode, onClick = { onSelect(mode) })
        Text(text = label, modifier = Modifier.padding(start = 8.dp))
    }
}
