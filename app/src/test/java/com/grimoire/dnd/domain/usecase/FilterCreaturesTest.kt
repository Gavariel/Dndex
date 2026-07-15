package com.grimoire.dnd.domain.usecase

import com.grimoire.dnd.domain.model.ChallengeRating
import com.grimoire.dnd.domain.model.CreatureFilter
import com.grimoire.dnd.domain.model.CreatureQuery
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.domain.model.Feature
import com.grimoire.dnd.domain.model.SortOrder
import com.grimoire.dnd.testutil.testCreature
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterCreaturesTest {

    private val goblin = testCreature(
        id = "goblin",
        nameFr = "Gobelin",
        nameOriginal = "Goblin",
        type = "Fée",
        size = CreatureSize.PETITE,
        challengeRating = ChallengeRating(0.25, "1/4"),
        habitat = listOf("grottes"),
        tags = listOf("gobelinoïde")
    )
    private val troll = testCreature(
        id = "troll",
        nameFr = "Troll",
        nameOriginal = "Troll",
        type = "Géant",
        size = CreatureSize.GRANDE,
        challengeRating = ChallengeRating(5.0, "5"),
        habitat = listOf("montagnes"),
        actions = listOf(Feature("Déchirure", "Une attaque féroce."))
    )
    private val ghost = testCreature(
        id = "ghost",
        nameFr = "Fantôme",
        nameOriginal = "Ghost",
        type = "Mort-vivant",
        size = CreatureSize.MOYENNE,
        challengeRating = ChallengeRating(4.0, "4"),
        isFavorite = true
    )
    private val all = listOf(goblin, troll, ghost)

    @Test
    fun `recherche par nom francais insensible a la casse et aux accents`() {
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = "fantome"))
        assertEquals(listOf(ghost), result)
    }

    @Test
    fun `recherche par nom original`() {
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = "Goblin"))
        assertEquals(listOf(goblin), result)
    }

    @Test
    fun `recherche par type`() {
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = "géant"))
        assertEquals(listOf(troll), result)
    }

    @Test
    fun `recherche par habitat`() {
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = "montagnes"))
        assertEquals(listOf(troll), result)
    }

    @Test
    fun `recherche par nom d une action`() {
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = "Déchirure"))
        assertEquals(listOf(troll), result)
    }

    @Test
    fun `recherche vide ne filtre rien`() {
        // Le tri alphabétique par défaut de CreatureQuery s'applique toujours : Fantôme, Gobelin, Troll.
        val result = FilterCreatures.apply(all, CreatureQuery(searchText = ""))
        assertEquals(listOf(ghost, goblin, troll), result)
    }

    @Test
    fun `filtre par taille`() {
        val result = FilterCreatures.apply(all, CreatureQuery(filter = CreatureFilter(sizes = setOf(CreatureSize.GRANDE))))
        assertEquals(listOf(troll), result)
    }

    @Test
    fun `filtre par plage de challenge rating`() {
        val result = FilterCreatures.apply(
            all,
            CreatureQuery(filter = CreatureFilter(minChallengeRating = 1.0, maxChallengeRating = 4.5))
        )
        assertEquals(listOf(ghost), result)
    }

    @Test
    fun `filtre favoris uniquement`() {
        val result = FilterCreatures.apply(all, CreatureQuery(filter = CreatureFilter(favoritesOnly = true)))
        assertEquals(listOf(ghost), result)
    }

    @Test
    fun `filtre vide ne restreint rien`() {
        val result = FilterCreatures.apply(all, CreatureQuery(filter = CreatureFilter()))
        assertEquals(listOf(ghost, goblin, troll), result)
    }

    @Test
    fun `tri alphabetique`() {
        val result = FilterCreatures.apply(all, CreatureQuery(sortOrder = SortOrder.ALPHABETICAL))
        assertEquals(listOf(ghost, goblin, troll), result) // Fantôme, Gobelin, Troll
    }

    @Test
    fun `tri par challenge rating croissant`() {
        val result = FilterCreatures.apply(all, CreatureQuery(sortOrder = SortOrder.CHALLENGE_RATING))
        assertEquals(listOf(goblin, ghost, troll), result)
    }

    @Test
    fun `tri par taille croissante`() {
        val result = FilterCreatures.apply(all, CreatureQuery(sortOrder = SortOrder.SIZE))
        assertEquals(listOf(goblin, ghost, troll), result)
    }

    @Test
    fun `recherche puis filtre puis tri se combinent`() {
        val result = FilterCreatures.apply(
            all,
            CreatureQuery(
                searchText = "o",
                filter = CreatureFilter(minChallengeRating = 0.0),
                sortOrder = SortOrder.ALPHABETICAL
            )
        )
        assertEquals(listOf(ghost, goblin, troll), result)
    }
}
