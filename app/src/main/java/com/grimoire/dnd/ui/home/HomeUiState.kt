package com.grimoire.dnd.ui.home

import com.grimoire.dnd.domain.model.CreatureSummary

data class HomeUiState(
    val isLoading: Boolean = true,
    val hasAnyCreatures: Boolean = false,
    val featured: CreatureSummary? = null,
    val favorites: List<CreatureSummary> = emptyList(),
    val recent: List<CreatureSummary> = emptyList()
)
