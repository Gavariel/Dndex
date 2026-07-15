package com.grimoire.dnd.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grimoire.dnd.domain.model.ThemeMode
import com.grimoire.dnd.domain.repository.CreatureRepository
import com.grimoire.dnd.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val creatureRepository: CreatureRepository
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = preferencesRepository.observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun resetLocalData() {
        viewModelScope.launch { creatureRepository.resetLocalData() }
    }
}
