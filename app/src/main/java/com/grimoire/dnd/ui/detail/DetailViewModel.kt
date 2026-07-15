package com.grimoire.dnd.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grimoire.dnd.domain.repository.CreatureRepository
import com.grimoire.dnd.ui.navigation.GrimoireDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CreatureRepository
) : ViewModel() {

    private val creatureId: String = checkNotNull(savedStateHandle[GrimoireDestination.Detail.ARG_CREATURE_ID])

    val uiState: StateFlow<DetailUiState> = repository.observeCreature(creatureId)
        .map { creature -> if (creature != null) DetailUiState.Success(creature) else DetailUiState.NotFound(creatureId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState.Loading)

    init {
        viewModelScope.launch { repository.recordView(creatureId) }
    }

    fun toggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(creatureId) }
    }
}
