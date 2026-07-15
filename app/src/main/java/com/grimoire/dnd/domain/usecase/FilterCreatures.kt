package com.grimoire.dnd.domain.usecase

import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.CreatureFilter
import com.grimoire.dnd.domain.model.CreatureQuery
import com.grimoire.dnd.domain.model.SortOrder
import java.text.Normalizer

/**
 * Recherche, filtrage et tri d'un catalogue de créatures. Fonction pure et testable, sans
 * dépendance Android : le catalogue tient en mémoire (quelques dizaines d'entrées au MVP).
 * À migrer vers une recherche Room FTS si le catalogue grossit significativement.
 */
object FilterCreatures {

    fun apply(creatures: List<Creature>, query: CreatureQuery): List<Creature> {
        val searched = search(creatures, query.searchText)
        val filtered = filter(searched, query.filter)
        return sort(filtered, query.sortOrder)
    }

    private fun search(creatures: List<Creature>, rawText: String): List<Creature> {
        val text = normalize(rawText)
        if (text.isBlank()) return creatures
        return creatures.filter { creature ->
            val haystack = buildList {
                add(creature.nameFr)
                creature.nameOriginal?.let(::add)
                creature.type?.let(::add)
                addAll(creature.habitat)
                addAll(creature.tags)
                add(creature.source.name)
                addAll(creature.traits.map { it.name })
                addAll(creature.actions.map { it.name })
                addAll(creature.reactions.map { it.name })
                addAll(creature.legendaryActions.map { it.name })
            }
            haystack.any { normalize(it).contains(text) }
        }
    }

    private fun filter(creatures: List<Creature>, filter: CreatureFilter): List<Creature> {
        if (filter.isEmpty) return creatures
        return creatures.filter { creature ->
            (filter.types.isEmpty() || creature.type in filter.types) &&
                (filter.sizes.isEmpty() || creature.size in filter.sizes) &&
                (filter.minChallengeRating == null || (creature.challengeRating?.value ?: -1.0) >= filter.minChallengeRating) &&
                (filter.maxChallengeRating == null || (creature.challengeRating?.value ?: Double.MAX_VALUE) <= filter.maxChallengeRating) &&
                (filter.environments.isEmpty() || creature.habitat.any { it in filter.environments }) &&
                (filter.alignments.isEmpty() || creature.alignment in filter.alignments) &&
                (filter.sources.isEmpty() || creature.source.name in filter.sources) &&
                (!filter.favoritesOnly || creature.isFavorite)
        }
    }

    private fun sort(creatures: List<Creature>, sortOrder: SortOrder): List<Creature> = when (sortOrder) {
        SortOrder.ALPHABETICAL -> creatures.sortedBy { normalize(it.nameFr) }
        SortOrder.CHALLENGE_RATING -> creatures.sortedBy { it.challengeRating?.value ?: -1.0 }
        SortOrder.SIZE -> creatures.sortedBy { it.size?.ordinal ?: -1 }
        SortOrder.RECENTLY_VIEWED -> creatures.sortedByDescending { it.lastViewedAtEpochMillis ?: -1L }
    }

    /** Retire les accents pour une recherche/tri insensibles aux diacritiques, sans dépendance externe. */
    private fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{Mn}+"), "").lowercase()
    }
}
