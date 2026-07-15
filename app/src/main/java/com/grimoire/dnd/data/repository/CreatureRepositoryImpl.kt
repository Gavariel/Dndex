package com.grimoire.dnd.data.repository

import com.grimoire.dnd.data.assetsource.CreatureAssetSource
import com.grimoire.dnd.data.assetsource.dto.CreatureDto
import com.grimoire.dnd.data.local.room.CreatureDao
import com.grimoire.dnd.data.local.room.CreatureEntity
import com.grimoire.dnd.data.mapper.toDomain
import com.grimoire.dnd.di.IoDispatcher
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.repository.CreatureRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * Implémentation unique de [CreatureRepository] pour le MVP : catalogue chargé une fois depuis
 * les assets puis mis en cache dans Room. Remplacer [CreatureAssetSource] par une source réseau
 * plus tard ne demande aucun changement côté UI ou domaine.
 */
@Singleton
class CreatureRepositoryImpl @Inject constructor(
    private val dao: CreatureDao,
    private val assetSource: CreatureAssetSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CreatureRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val seedMutex = Mutex()
    private var seeded = false

    override fun observeAllCreatures(): Flow<List<Creature>> = flow {
        ensureSeeded()
        emitAll(dao.observeAll().map { entities -> entities.mapNotNull { it.toDomainOrNull() } })
    }.flowOn(ioDispatcher)

    override fun observeCreature(id: String): Flow<Creature?> = flow {
        ensureSeeded()
        emitAll(dao.observeById(id).map { it?.toDomainOrNull() })
    }.flowOn(ioDispatcher)

    override suspend fun toggleFavorite(id: String) {
        val current = dao.isFavorite(id) ?: false
        dao.setFavorite(id, !current)
    }

    override suspend fun recordView(id: String) {
        dao.setLastViewed(id, System.currentTimeMillis())
    }

    override suspend fun resetLocalData() {
        dao.clearFavorites()
        dao.clearHistory()
    }

    private suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            if (dao.count() == 0) {
                val entities = assetSource.loadCreatures().map { it.toEntity() }
                dao.insertAll(entities)
            }
            seeded = true
        }
    }

    private fun CreatureDto.toEntity() = CreatureEntity(id = id, payloadJson = json.encodeToString(CreatureDto.serializer(), this))

    private fun CreatureEntity.toDomainOrNull(): Creature? =
        runCatching { json.decodeFromString(CreatureDto.serializer(), payloadJson) }
            .getOrNull()
            ?.toDomain(isFavorite = isFavorite, lastViewedAtEpochMillis = lastViewedAtEpochMillis)
}
