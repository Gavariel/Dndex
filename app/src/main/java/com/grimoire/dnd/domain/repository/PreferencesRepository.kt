package com.grimoire.dnd.domain.repository

import com.grimoire.dnd.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Préférences utilisateur strictement locales (aucun compte, aucune synchronisation). */
interface PreferencesRepository {
    fun observeThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
