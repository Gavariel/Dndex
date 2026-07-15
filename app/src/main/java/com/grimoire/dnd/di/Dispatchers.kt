package com.grimoire.dnd.di

import javax.inject.Qualifier

/** Permet d'injecter un CoroutineDispatcher de test à la place de Dispatchers.IO dans les tests unitaires. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher
