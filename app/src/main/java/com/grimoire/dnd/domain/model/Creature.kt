package com.grimoire.dnd.domain.model

/**
 * Modèle interne stable d'une créature, indépendant du format de la source (JSON, Room, API
 * future). Chaque champ optionnel n'est renseigné que si la source le fournit : l'UI masque
 * systématiquement une section dont la valeur est nulle ou une liste vide.
 */
data class Creature(
    val id: String,
    val nameFr: String,
    val nameOriginal: String?,
    val mainImage: ImageReference,
    val gallery: List<ImageReference> = emptyList(),
    val source: SourceReference,
    val type: String?,
    val subtype: String?,
    val size: CreatureSize?,
    val alignment: String?,
    val challengeRating: ChallengeRating?,
    val experiencePoints: Int?,
    val armorClass: ArmorClass?,
    val hitPoints: HitPoints?,
    val speed: Speed?,
    val abilityScores: AbilityScores?,
    val savingThrows: List<SavingThrow> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val damageVulnerabilities: List<String> = emptyList(),
    val damageResistances: List<String> = emptyList(),
    val damageImmunities: List<String> = emptyList(),
    val conditionImmunities: List<String> = emptyList(),
    val senses: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val habitat: List<String> = emptyList(),
    val description: String?,
    val lore: String?,
    val traits: List<Feature> = emptyList(),
    val actions: List<Feature> = emptyList(),
    val reactions: List<Feature> = emptyList(),
    val legendaryActions: List<Feature> = emptyList(),
    val lairActions: List<Feature> = emptyList(),
    val variants: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val lastViewedAtEpochMillis: Long? = null
)

/** Projection légère utilisée par les cartes du bestiaire et de l'accueil : évite de charger le détail complet dans les listes. */
data class CreatureSummary(
    val id: String,
    val nameFr: String,
    val nameOriginal: String?,
    val mainImage: ImageReference,
    val type: String?,
    val size: CreatureSize?,
    val challengeRating: ChallengeRating?,
    val isFavorite: Boolean,
    val lastViewedAtEpochMillis: Long? = null
)

fun Creature.toSummary() = CreatureSummary(
    id = id,
    nameFr = nameFr,
    nameOriginal = nameOriginal,
    mainImage = mainImage,
    type = type,
    size = size,
    challengeRating = challengeRating,
    isFavorite = isFavorite,
    lastViewedAtEpochMillis = lastViewedAtEpochMillis
)
