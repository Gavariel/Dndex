package com.grimoire.dnd.domain.usecase

import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.FilterOptions

/** Construit les valeurs de filtre disponibles à partir du catalogue réellement chargé (jamais figées en dur). */
object BuildFilterOptions {

    fun from(creatures: List<Creature>): FilterOptions = FilterOptions(
        types = creatures.mapNotNull { it.type }.distinct().sorted(),
        sizes = creatures.mapNotNull { it.size }.distinct().sortedBy { it.ordinal },
        environments = creatures.flatMap { it.habitat }.distinct().sorted(),
        alignments = creatures.mapNotNull { it.alignment }.distinct().sorted(),
        sources = creatures.map { it.source.name }.distinct().sorted(),
        challengeRatings = creatures.mapNotNull { it.challengeRating }.distinctBy { it.value }.sortedBy { it.value }
    )
}
