package com.grimoire.dnd.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CreatureEntity::class], version = 1, exportSchema = true)
abstract class GrimoireDatabase : RoomDatabase() {
    abstract fun creatureDao(): CreatureDao
}
