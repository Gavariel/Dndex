package com.grimoire.dnd.data.assetsource.dto

import kotlinx.serialization.Serializable

/**
 * Représentation brute du JSON de démonstration (assets/creatures/creatures.json). Reflète
 * fidèlement le format du fichier source : la conversion vers le modèle interne stable se fait
 * exclusivement dans data/mapper/CreatureMapper.kt, jamais directement dans l'UI.
 */
@Serializable
data class CreatureDto(
    val id: String,
    val nameFr: String,
    val nameOriginal: String? = null,
    val mainImage: ImageDto? = null,
    val gallery: List<ImageDto> = emptyList(),
    val source: SourceDto,
    val type: String? = null,
    val subtype: String? = null,
    val size: String? = null,
    val alignment: String? = null,
    val challengeRating: String? = null,
    val experiencePoints: Int? = null,
    val armorClass: ArmorClassDto? = null,
    val hitPoints: HitPointsDto? = null,
    val speed: SpeedDto? = null,
    val abilityScores: AbilityScoresDto? = null,
    val savingThrows: List<SavingThrowDto> = emptyList(),
    val skills: List<SkillDto> = emptyList(),
    val damageVulnerabilities: List<String> = emptyList(),
    val damageResistances: List<String> = emptyList(),
    val damageImmunities: List<String> = emptyList(),
    val conditionImmunities: List<String> = emptyList(),
    val senses: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val habitat: List<String> = emptyList(),
    val description: String? = null,
    val lore: String? = null,
    val traits: List<FeatureDto> = emptyList(),
    val actions: List<FeatureDto> = emptyList(),
    val reactions: List<FeatureDto> = emptyList(),
    val legendaryActions: List<FeatureDto> = emptyList(),
    val lairActions: List<FeatureDto> = emptyList(),
    val variants: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)

@Serializable
data class ImageDto(
    val url: String,
    val author: String? = null,
    val sourceName: String,
    val sourceUrl: String,
    val license: String
)

@Serializable
data class SourceDto(
    val name: String,
    val edition: String? = null,
    val url: String,
    val license: String,
    val retrievedOn: String
)

@Serializable
data class ArmorClassDto(
    val value: Int,
    val note: String? = null
)

@Serializable
data class HitPointsDto(
    val average: Int,
    val diceFormula: String? = null
)

@Serializable
data class SpeedDto(
    val walk: Int? = null,
    val fly: Int? = null,
    val swim: Int? = null,
    val climb: Int? = null,
    val burrow: Int? = null,
    val hover: Boolean = false
)

@Serializable
data class AbilityScoresDto(
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int
)

@Serializable
data class SavingThrowDto(
    val ability: String,
    val modifier: Int
)

@Serializable
data class SkillDto(
    val name: String,
    val modifier: Int
)

@Serializable
data class FeatureDto(
    val name: String,
    val description: String
)
