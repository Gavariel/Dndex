package com.grimoire.dnd.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.grimoire.dnd.ui.navigation.GrimoireNavGraph
import com.grimoire.dnd.ui.theme.GrimoireTheme

@Composable
fun GrimoireApp(viewModel: MainViewModel = hiltViewModel()) {
    val themeMode by viewModel.themeMode.collectAsState()
    GrimoireTheme(themeMode = themeMode) {
        Surface(modifier = Modifier.fillMaxSize()) {
            GrimoireNavGraph()
        }
    }
}
