package com.grimoire.dnd.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatureDao {

    @Query("SELECT * FROM creatures")
    fun observeAll(): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures WHERE id = :id")
    fun observeById(id: String): Flow<CreatureEntity?>

    @Query("SELECT COUNT(*) FROM creatures")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<CreatureEntity>)

    @Query("UPDATE creatures SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("SELECT isFavorite FROM creatures WHERE id = :id")
    suspend fun isFavorite(id: String): Boolean?

    @Query("UPDATE creatures SET lastViewedAtEpochMillis = :timestamp WHERE id = :id")
    suspend fun setLastViewed(id: String, timestamp: Long)

    @Query("UPDATE creatures SET isFavorite = 0")
    suspend fun clearFavorites()

    @Query("UPDATE creatures SET lastViewedAtEpochMillis = NULL")
    suspend fun clearHistory()
}
