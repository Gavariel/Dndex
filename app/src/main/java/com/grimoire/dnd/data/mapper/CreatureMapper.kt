package com.grimoire.dnd.data.mapper

import com.grimoire.dnd.data.assetsource.dto.ArmorClassDto
import com.grimoire.dnd.data.assetsource.dto.CreatureDto
import com.grimoire.dnd.data.assetsource.dto.FeatureDto
import com.grimoire.dnd.data.assetsource.dto.HitPointsDto
import com.grimoire.dnd.data.assetsource.dto.ImageDto
import com.grimoire.dnd.data.assetsource.dto.SavingThrowDto
import com.grimoire.dnd.data.assetsource.dto.SkillDto
import com.grimoire.dnd.data.assetsource.dto.SourceDto
import com.grimoire.dnd.data.assetsource.dto.SpeedDto
import com.grimoire.dnd.domain.model.Ability
import com.grimoire.dnd.domain.model.AbilityScores
import com.grimoire.dnd.domain.model.ArmorClass
import com.grimoire.dnd.domain.model.ChallengeRating
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.domain.model.Feature
import com.grimoire.dnd.domain.model.HitPoints
import com.grimoire.dnd.domain.model.ImageAttribution
import com.grimoire.dnd.domain.model.ImageReference
import com.grimoire.dnd.domain.model.SavingThrow
import com.grimoire.dnd.domain.model.Skill
import com.grimoire.dnd.domain.model.SourceReference
import com.grimoire.dnd.domain.model.Speed

/**
 * Seul point de conversion entre le format brut du JSON de démonstration et le modèle interne
 * stable. Une valeur mal formée dans la source n'interrompt jamais le chargement : elle est
 * simplement ignorée (voir [runCatching]) plutôt que de faire planter l'application.
 */
fun CreatureDto.toDomain(isFavorite: Boolean = false, lastViewedAtEpochMillis: Long? = null): Creature = Creature(
    id = id,
    nameFr = nameFr,
    nameOriginal = nameOriginal,
    mainImage = mainImage.toDomain(),
    gallery = gallery.map { it.toDomain() },
    source = source.toDomain(),
    type = type,
    subtype = subtype,
    size = size?.let { runCatching { CreatureSize.valueOf(it) }.getOrNull() },
    alignment = alignment,
    challengeRating = challengeRating?.let(::parseChallengeRating),
    experiencePoints = experiencePoints,
    armorClass = armorClass?.toDomain(),
    hitPoints = hitPoints?.toDomain(),
    speed = speed?.toDomain(),
    abilityScores = abilityScores?.let {
        AbilityScores(it.strength, it.dexterity, it.constitution, it.intelligence, it.wisdom, it.charisma)
    },
    savingThrows = savingThrows.mapNotNull { it.toDomain() },
    skills = skills.map { it.toDomain() },
    damageVulnerabilities = damageVulnerabilities,
    damageResistances = damageResistances,
    damageImmunities = damageImmunities,
    conditionImmunities = conditionImmunities,
    senses = senses,
    languages = languages,
    habitat = habitat,
    description = description,
    lore = lore,
    traits = traits.map { it.toDomain() },
    actions = actions.map { it.toDomain() },
    reactions = reactions.map { it.toDomain() },
    legendaryActions = legendaryActions.map { it.toDomain() },
    lairActions = lairActions.map { it.toDomain() },
    variants = variants,
    tags = tags,
    isFavorite = isFavorite,
    lastViewedAtEpochMillis = lastViewedAtEpochMillis
)

private fun ImageDto?.toDomain(): ImageReference = when (this) {
    null -> ImageReference.None
    else -> ImageReference.Remote(
        url = url,
        attribution = ImageAttribution(author = author, sourceName = sourceName, sourceUrl = sourceUrl, license = license)
    )
}

private fun SourceDto.toDomain() = SourceReference(
    name = name,
    edition = edition,
    url = url,
    license = license,
    retrievedOn = retrievedOn
)

private fun ArmorClassDto.toDomain() = ArmorClass(value = value, note = note)

private fun HitPointsDto.toDomain() = HitPoints(average = average, diceFormula = diceFormula)

private fun SpeedDto.toDomain() = Speed(walk = walk, fly = fly, swim = swim, climb = climb, burrow = burrow, hover = hover)

private fun SavingThrowDto.toDomain(): SavingThrow? =
    runCatching { Ability.valueOf(ability) }.getOrNull()?.let { SavingThrow(it, modifier) }

private fun SkillDto.toDomain() = Skill(name = name, modifier = modifier)

private fun FeatureDto.toDomain() = Feature(name = name, description = description)

/** Convertit une notation de Challenge Rating officielle ("0", "1/8", "1/2", "5"…) en valeur numérique triable. */
fun parseChallengeRating(label: String): ChallengeRating {
    val value = if ("/" in label) {
        val (numerator, denominator) = label.split("/", limit = 2)
        numerator.trim().toDouble() / denominator.trim().toDouble()
    } else {
        label.trim().toDouble()
    }
    return ChallengeRating(value = value, label = label)
}
