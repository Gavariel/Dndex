package com.grimoire.dnd.ui.bestiary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.CreatureFilter
import com.grimoire.dnd.domain.model.CreatureQuery
import com.grimoire.dnd.domain.model.SortOrder
import com.grimoire.dnd.domain.model.toSummary
import com.grimoire.dnd.domain.repository.CreatureRepository
import com.grimoire.dnd.domain.usecase.BuildFilterOptions
import com.grimoire.dnd.domain.usecase.FilterCreatures
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BestiaryViewModel @Inject constructor(
    private val repository: CreatureRepository
) : ViewModel() {

    private val creaturesFlow: StateFlow<List<Creature>> = repository.observeAllCreatures()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val queryFlow = MutableStateFlow(CreatureQuery())
    private val isGridViewFlow = MutableStateFlow(true)

    val uiState: StateFlow<BestiaryUiState> = combine(
        creaturesFlow, queryFlow, isGridViewFlow
    ) { creatures, query, isGridView ->
        BestiaryUiState(
            isLoading = false,
            query = query,
            results = FilterCreatures.apply(creatures, query).map { it.toSummary() },
            filterOptions = BuildFilterOptions.from(creatures),
            isGridView = isGridView
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BestiaryUiState())

    fun setSearchText(text: String) {
        queryFlow.update { it.copy(searchText = text) }
    }

    fun setFilter(filter: CreatureFilter) {
        queryFlow.update { it.copy(filter = filter) }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        queryFlow.update { it.copy(sortOrder = sortOrder) }
    }

    fun resetFilters() {
        queryFlow.update { it.copy(filter = CreatureFilter()) }
    }

    fun toggleGridView() {
        isGridViewFlow.update { !it }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }
}
