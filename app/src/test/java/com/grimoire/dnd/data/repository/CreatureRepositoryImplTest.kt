package com.grimoire.dnd.data.repository

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreatureRepositoryImplTest {

    private fun buildRepository(
        dao: FakeCreatureDao = FakeCreatureDao(),
        assetSource: FakeCreatureAssetSource = FakeCreatureAssetSource()
    ) = CreatureRepositoryImpl(dao, assetSource, UnconfinedTestDispatcher())

    @Test
    fun `charge le catalogue depuis les assets lors de la premiere observation`() = runTest {
        val assetSource = FakeCreatureAssetSource()
        val repository = buildRepository(assetSource = assetSource)

        repository.observeAllCreatures().test {
            val creatures = awaitItem()
            assertEquals(2, creatures.size)
            assertEquals(1, assetSource.loadCallCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ne recharge pas les assets si le catalogue est deja en cache`() = runTest {
        val assetSource = FakeCreatureAssetSource()
        val repository = buildRepository(assetSource = assetSource)

        repository.observeAllCreatures().test { awaitItem(); cancelAndIgnoreRemainingEvents() }
        repository.observeAllCreatures().test { awaitItem(); cancelAndIgnoreRemainingEvents() }

        assertEquals(1, assetSource.loadCallCount)
    }

    @Test
    fun `toggleFavorite inverse l etat favori d une creature`() = runTest {
        val repository = buildRepository()
        repository.observeAllCreatures().test { awaitItem(); cancelAndIgnoreRemainingEvents() }

        repository.toggleFavorite("goblin")

        repository.observeCreature("goblin").test {
            assertTrue(awaitItem()?.isFavorite == true)
            cancelAndIgnoreRemainingEvents()
        }

        repository.toggleFavorite("goblin")

        repository.observeCreature("goblin").test {
            assertFalse(awaitItem()?.isFavorite == true)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `recordView horodate la derniere consultation`() = runTest {
        val repository = buildRepository()
        repository.observeAllCreatures().test { awaitItem(); cancelAndIgnoreRemainingEvents() }

        repository.recordView("troll")

        repository.observeCreature("troll").test {
            assertTrue((awaitItem()?.lastViewedAtEpochMillis ?: 0L) > 0L)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetLocalData efface favoris et historique sans toucher au catalogue`() = runTest {
        val repository = buildRepository()
        repository.observeAllCreatures().test { awaitItem(); cancelAndIgnoreRemainingEvents() }
        repository.toggleFavorite("goblin")
        repository.recordView("goblin")

        repository.resetLocalData()

        repository.observeCreature("goblin").test {
            val creature = awaitItem()
            assertFalse(creature?.isFavorite == true)
            assertEquals(null, creature?.lastViewedAtEpochMillis)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `observeCreature renvoie null pour un identifiant inconnu`() = runTest {
        val repository = buildRepository()

        repository.observeCreature("inexistant").test {
            assertEquals(null, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
