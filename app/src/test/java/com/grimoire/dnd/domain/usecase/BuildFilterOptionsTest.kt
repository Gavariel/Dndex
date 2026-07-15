package com.grimoire.dnd.domain.usecase

import com.grimoire.dnd.domain.model.ChallengeRating
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.testutil.testCreature
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildFilterOptionsTest {

    @Test
    fun `derive uniquement les valeurs presentes dans le catalogue, sans doublon, triees`() {
        val creatures = listOf(
            testCreature(id = "a", type = "Géant", size = CreatureSize.GRANDE, challengeRating = ChallengeRating(5.0, "5"), habitat = listOf("montagnes")),
            testCreature(id = "b", type = "Fée", size = CreatureSize.PETITE, challengeRating = ChallengeRating(0.25, "1/4"), habitat = listOf("grottes")),
            testCreature(id = "c", type = "Fée", size = CreatureSize.PETITE, challengeRating = ChallengeRating(0.25, "1/4"), habitat = listOf("grottes"))
        )

        val options = BuildFilterOptions.from(creatures)

        assertEquals(listOf("Fée", "Géant"), options.types)
        assertEquals(listOf(CreatureSize.PETITE, CreatureSize.GRANDE), options.sizes)
        assertEquals(listOf("grottes", "montagnes"), options.environments)
        assertEquals(listOf("1/4", "5"), options.challengeRatings.map { it.label })
    }

    @Test
    fun `catalogue vide produit des options vides`() {
        val options = BuildFilterOptions.from(emptyList())

        assertEquals(emptyList<String>(), options.types)
        assertEquals(emptyList<CreatureSize>(), options.sizes)
        assertEquals(emptyList<String>(), options.sources)
    }
}
