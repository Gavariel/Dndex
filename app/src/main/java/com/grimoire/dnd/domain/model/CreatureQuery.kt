package com.grimoire.dnd.domain.model

enum class SortOrder {
    ALPHABETICAL,
    CHALLENGE_RATING,
    SIZE,
    RECENTLY_VIEWED
}

/** Critères de filtrage combinables ; un ensemble vide signifie "pas de restriction sur ce champ". */
data class CreatureFilter(
    val types: Set<String> = emptySet(),
    val sizes: Set<CreatureSize> = emptySet(),
    val minChallengeRating: Double? = null,
    val maxChallengeRating: Double? = null,
    val environments: Set<String> = emptySet(),
    val alignments: Set<String> = emptySet(),
    val sources: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false
) {
    val isEmpty: Boolean
        get() = this == CreatureFilter()
}

data class CreatureQuery(
    val searchText: String = "",
    val filter: CreatureFilter = CreatureFilter(),
    val sortOrder: SortOrder = SortOrder.ALPHABETICAL
)

/** Valeurs disponibles pour chaque filtre, dérivées du catalogue chargé (jamais codées en dur). */
data class FilterOptions(
    val types: List<String>,
    val sizes: List<CreatureSize>,
    val environments: List<String>,
    val alignments: List<String>,
    val sources: List<String>,
    val challengeRatings: List<ChallengeRating> = emptyList()
)
