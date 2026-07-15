package com.grimoire.dnd.di

import android.content.Context
import androidx.room.Room
import com.grimoire.dnd.data.local.room.CreatureDao
import com.grimoire.dnd.data.local.room.GrimoireDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "grimoire.db"

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideGrimoireDatabase(@ApplicationContext context: Context): GrimoireDatabase =
        Room.databaseBuilder(context, GrimoireDatabase::class.java, DATABASE_NAME).build()

    @Provides
    fun provideCreatureDao(database: GrimoireDatabase): CreatureDao = database.creatureDao()
}
