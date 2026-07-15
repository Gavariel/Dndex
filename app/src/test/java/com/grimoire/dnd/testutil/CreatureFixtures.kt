package com.grimoire.dnd.testutil

import com.grimoire.dnd.domain.model.ChallengeRating
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.domain.model.Feature
import com.grimoire.dnd.domain.model.ImageReference
import com.grimoire.dnd.domain.model.SourceReference

/** Fabrique une créature minimale pour les tests, avec uniquement les champs utiles surchargeables. */
fun testCreature(
    id: String = "goblin",
    nameFr: String = "Gobelin",
    nameOriginal: String? = "Goblin",
    type: String? = "Fée",
    size: CreatureSize? = CreatureSize.PETITE,
    challengeRating: ChallengeRating? = ChallengeRating(0.25, "1/4"),
    habitat: List<String> = emptyList(),
    tags: List<String> = emptyList(),
    sourceName: String = "SRD 5.2.1",
    alignment: String? = null,
    actions: List<Feature> = emptyList(),
    isFavorite: Boolean = false,
    lastViewedAtEpochMillis: Long? = null
) = Creature(
    id = id,
    nameFr = nameFr,
    nameOriginal = nameOriginal,
    mainImage = ImageReference.None,
    source = SourceReference(
        name = sourceName,
        edition = "5e (2024)",
        url = "https://www.dndbeyond.com/srd",
        license = "CC BY 4.0",
        retrievedOn = "2026-07-15"
    ),
    type = type,
    subtype = null,
    size = size,
    alignment = alignment,
    challengeRating = challengeRating,
    experiencePoints = null,
    armorClass = null,
    hitPoints = null,
    speed = null,
    abilityScores = null,
    habitat = habitat,
    description = null,
    lore = null,
    actions = actions,
    tags = tags,
    isFavorite = isFavorite,
    lastViewedAtEpochMillis = lastViewedAtEpochMillis
)
