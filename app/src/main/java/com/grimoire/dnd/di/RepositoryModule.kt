package com.grimoire.dnd.di

import com.grimoire.dnd.data.assetsource.AndroidCreatureAssetSource
import com.grimoire.dnd.data.assetsource.CreatureAssetSource
import com.grimoire.dnd.data.local.datastore.PreferencesRepositoryImpl
import com.grimoire.dnd.data.repository.CreatureRepositoryImpl
import com.grimoire.dnd.domain.repository.CreatureRepository
import com.grimoire.dnd.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCreatureRepository(impl: CreatureRepositoryImpl): CreatureRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindCreatureAssetSource(impl: AndroidCreatureAssetSource): CreatureAssetSource
}
