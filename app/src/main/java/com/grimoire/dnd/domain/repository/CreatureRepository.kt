package com.grimoire.dnd.domain.repository

import com.grimoire.dnd.domain.model.Creature
import kotlinx.coroutines.flow.Flow

/**
 * Source unique de vérité pour les créatures. L'UI ne dépend que de cette interface : le
 * catalogue peut demain provenir d'une API sans que le reste de l'application soit modifié.
 */
interface CreatureRepository {
    fun observeAllCreatures(): Flow<List<Creature>>
    fun observeCreature(id: String): Flow<Creature?>
    suspend fun toggleFavorite(id: String)
    suspend fun recordView(id: String)
    suspend fun resetLocalData()
}
