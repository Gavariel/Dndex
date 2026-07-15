package com.grimoire.dnd.ui.bestiary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.grimoire.dnd.domain.model.CreatureFilter
import com.grimoire.dnd.domain.model.SortOrder
import com.grimoire.dnd.ui.common.CreatureCard
import com.grimoire.dnd.ui.common.CreatureListItem
import com.grimoire.dnd.ui.common.EmptyState

@Composable
fun BestiaryRoute(
    onOpenCreature: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: BestiaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    BestiaryScreen(
        uiState = uiState,
        onOpenCreature = onOpenCreature,
        onBack = onBack,
        onSearchTextChange = viewModel::setSearchText,
        onSortOrderChange = viewModel::setSortOrder,
        onApplyFilter = viewModel::setFilter,
        onResetFilters = viewModel::resetFilters,
        onToggleGridView = viewModel::toggleGridView,
        onToggleFavorite = viewModel::toggleFavorite
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BestiaryScreen(
    uiState: BestiaryUiState,
    onOpenCreature: (String) -> Unit,
    onBack: () -> Unit,
    onSearchTextChange: (String) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onApplyFilter: (CreatureFilter) -> Unit,
    onResetFilters: () -> Unit,
    onToggleGridView: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.bestiary_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = onToggleGridView) {
                        Icon(
                            imageVector = if (uiState.isGridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = stringResource(
                                if (uiState.isGridView) R.string.bestiary_toggle_list else R.string.bestiary_toggle_grid
                            )
                        )
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Filled.Sort, contentDescription = stringResource(R.string.bestiary_sort))
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            SortOrder.entries.forEach { sortOrder ->
                                DropdownMenuItem(
                                    text = { Text(sortOrderLabel(sortOrder)) },
                                    onClick = {
                                        onSortOrderChange(sortOrder)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(Icons.Filled.FilterList, contentDescription = stringResource(R.string.bestiary_filters))
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                return@Box
            }

            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = uiState.query.searchText,
                    onValueChange = onSearchTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    placeholder = { Text(stringResource(R.string.home_search_placeholder)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.query.searchText.isNotEmpty()) {
                            IconButton(onClick = { onSearchTextChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                            }
                        }
                    },
                    singleLine = true
                )

                if (uiState.results.isEmpty()) {
                    EmptyState(
                        message = stringResource(R.string.bestiary_empty_results),
                        actionLabel = stringResource(R.string.bestiary_empty_reset_action),
                        onAction = onResetFilters,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (uiState.isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.results, key = { it.id }) { creature ->
                            CreatureCard(
                                creature = creature,
                                onClick = { onOpenCreature(creature.id) },
                                onToggleFavorite = { onToggleFavorite(creature.id) }
                            )
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.results, key = { it.id }) { creature ->
                            CreatureListItem(
                                creature = creature,
                                onClick = { onOpenCreature(creature.id) },
                                onToggleFavorite = { onToggleFavorite(creature.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterSheet(
            currentFilter = uiState.query.filter,
            filterOptions = uiState.filterOptions,
            onApply = { filter ->
                onApplyFilter(filter)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Composable
private fun sortOrderLabel(sortOrder: SortOrder): String = when (sortOrder) {
    SortOrder.ALPHABETICAL -> stringResource(R.string.bestiary_sort_alphabetical)
    SortOrder.CHALLENGE_RATING -> stringResource(R.string.bestiary_sort_challenge_rating)
    SortOrder.SIZE -> stringResource(R.string.bestiary_sort_size)
    SortOrder.RECENTLY_VIEWED -> stringResource(R.string.bestiary_sort_recent)
}
