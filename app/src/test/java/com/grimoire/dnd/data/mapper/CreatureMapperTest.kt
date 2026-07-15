package com.grimoire.dnd.data.mapper

import com.grimoire.dnd.data.assetsource.dto.AbilityScoresDto
import com.grimoire.dnd.data.assetsource.dto.ArmorClassDto
import com.grimoire.dnd.data.assetsource.dto.CreatureDto
import com.grimoire.dnd.data.assetsource.dto.SavingThrowDto
import com.grimoire.dnd.data.assetsource.dto.SourceDto
import com.grimoire.dnd.domain.model.Ability
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.domain.model.ImageReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatureMapperTest {

    private fun minimalDto(
        size: String? = "PETITE",
        challengeRating: String? = "1/4",
        savingThrows: List<SavingThrowDto> = emptyList()
    ) = CreatureDto(
        id = "goblin",
        nameFr = "Gobelin",
        nameOriginal = "Goblin",
        source = SourceDto(name = "SRD 5.2.1", edition = "5e (2024)", url = "https://www.dndbeyond.com/srd", license = "CC BY 4.0", retrievedOn = "2026-07-15"),
        type = "Fée",
        size = size,
        challengeRating = challengeRating,
        armorClass = ArmorClassDto(value = 15),
        abilityScores = AbilityScoresDto(8, 15, 10, 10, 8, 8),
        savingThrows = savingThrows
    )

    @Test
    fun `mappe les champs de base vers le modele interne`() {
        val creature = minimalDto().toDomain()

        assertEquals("goblin", creature.id)
        assertEquals("Gobelin", creature.nameFr)
        assertEquals("Goblin", creature.nameOriginal)
        assertEquals(CreatureSize.PETITE, creature.size)
        assertEquals(15, creature.armorClass?.value)
        assertEquals(8, creature.abilityScores?.strength)
    }

    @Test
    fun `parse un challenge rating fractionnaire`() {
        val cr = parseChallengeRating("1/8")
        assertEquals(0.125, cr.value, 0.0001)
        assertEquals("1/8", cr.label)
    }

    @Test
    fun `parse un challenge rating entier`() {
        val cr = parseChallengeRating("5")
        assertEquals(5.0, cr.value, 0.0001)
    }

    @Test
    fun `une taille inconnue est ignoree sans planter`() {
        val creature = minimalDto(size = "ENORME_INCONNUE").toDomain()
        assertNull(creature.size)
    }

    @Test
    fun `une image absente devient ImageReference None`() {
        val creature = minimalDto().toDomain()
        assertTrue(creature.mainImage is ImageReference.None)
    }

    @Test
    fun `un jet de sauvegarde avec une capacite inconnue est ignore sans planter`() {
        val creature = minimalDto(
            savingThrows = listOf(SavingThrowDto(ability = "WISDOM", modifier = 0), SavingThrowDto(ability = "INCONNUE", modifier = 2))
        ).toDomain()

        assertEquals(1, creature.savingThrows.size)
        assertEquals(Ability.WISDOM, creature.savingThrows.first().ability)
    }

    @Test
    fun `favori et derniere consultation sont reportes depuis le cache local`() {
        val creature = minimalDto().toDomain(isFavorite = true, lastViewedAtEpochMillis = 42L)
        assertTrue(creature.isFavorite)
        assertEquals(42L, creature.lastViewedAtEpochMillis)
    }
}
