package com.grimoire.dnd.domain.model

/**
 * [value] permet le tri/filtrage numérique (ex. 0.125 pour "1/8") tandis que [label] conserve
 * la notation officielle telle qu'imprimée dans la source (ex. "1/8", "10").
 */
data class ChallengeRating(
    val value: Double,
    val label: String
)
