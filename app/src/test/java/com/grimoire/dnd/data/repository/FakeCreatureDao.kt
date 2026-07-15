package com.grimoire.dnd.data.repository

import com.grimoire.dnd.data.local.room.CreatureDao
import com.grimoire.dnd.data.local.room.CreatureEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Faux DAO en mémoire : permet de tester [com.grimoire.dnd.data.repository.CreatureRepositoryImpl] sans Room ni Android. */
class FakeCreatureDao : CreatureDao {

    private val entities = MutableStateFlow<Map<String, CreatureEntity>>(emptyMap())

    override fun observeAll(): Flow<List<CreatureEntity>> = entities.map { it.values.toList() }

    override fun observeById(id: String): Flow<CreatureEntity?> = entities.map { it[id] }

    override suspend fun count(): Int = entities.value.size

    override suspend fun insertAll(entities: List<CreatureEntity>) {
        this.entities.value = this.entities.value + entities.associateBy { it.id }
    }

    override suspend fun setFavorite(id: String, isFavorite: Boolean) {
        updateEntity(id) { it.copy(isFavorite = isFavorite) }
    }

    override suspend fun isFavorite(id: String): Boolean? = entities.value[id]?.isFavorite

    override suspend fun setLastViewed(id: String, timestamp: Long) {
        updateEntity(id) { it.copy(lastViewedAtEpochMillis = timestamp) }
    }

    override suspend fun clearFavorites() {
        entities.value = entities.value.mapValues { it.value.copy(isFavorite = false) }
    }

    override suspend fun clearHistory() {
        entities.value = entities.value.mapValues { it.value.copy(lastViewedAtEpochMillis = null) }
    }

    private fun updateEntity(id: String, transform: (CreatureEntity) -> CreatureEntity) {
        val current = entities.value[id] ?: return
        entities.value = entities.value + (id to transform(current))
    }
}
