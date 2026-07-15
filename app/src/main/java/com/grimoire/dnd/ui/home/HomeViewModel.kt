package com.grimoire.dnd.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.toSummary
import com.grimoire.dnd.domain.repository.CreatureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val MAX_HOME_ITEMS = 10

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: CreatureRepository
) : ViewModel() {

    private val creaturesFlow: StateFlow<List<Creature>> = repository.observeAllCreatures()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<HomeUiState> = creaturesFlow
        .map(::buildUiState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun buildUiState(creatures: List<Creature>): HomeUiState {
        if (creatures.isEmpty()) return HomeUiState(isLoading = false, hasAnyCreatures = false)
        val featuredIndex = Math.floorMod(LocalDate.now().toEpochDay(), creatures.size.toLong()).toInt()
        return HomeUiState(
            isLoading = false,
            hasAnyCreatures = true,
            featured = creatures[featuredIndex].toSummary(),
            favorites = creatures.filter { it.isFavorite }.take(MAX_HOME_ITEMS).map { it.toSummary() },
            recent = creatures
                .filter { it.lastViewedAtEpochMillis != null }
                .sortedByDescending { it.lastViewedAtEpochMillis }
                .take(MAX_HOME_ITEMS)
                .map { it.toSummary() }
        )
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { repository.toggleFavorite(id) }
    }

    fun pickRandomCreatureId(): String? = creaturesFlow.value.randomOrNull()?.id
}
