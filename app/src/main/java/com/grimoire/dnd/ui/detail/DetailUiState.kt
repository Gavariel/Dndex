package com.grimoire.dnd.ui.detail

import com.grimoire.dnd.domain.model.Creature

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val creature: Creature) : DetailUiState
    data class NotFound(val creatureId: String) : DetailUiState
}
