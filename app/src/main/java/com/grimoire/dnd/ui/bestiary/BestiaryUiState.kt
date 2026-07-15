package com.grimoire.dnd.ui.bestiary

import com.grimoire.dnd.domain.model.CreatureQuery
import com.grimoire.dnd.domain.model.CreatureSummary
import com.grimoire.dnd.domain.model.FilterOptions

data class BestiaryUiState(
    val isLoading: Boolean = true,
    val query: CreatureQuery = CreatureQuery(),
    val results: List<CreatureSummary> = emptyList(),
    val filterOptions: FilterOptions = FilterOptions(emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
    val isGridView: Boolean = true
)
