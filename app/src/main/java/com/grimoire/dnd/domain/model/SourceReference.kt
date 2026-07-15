package com.grimoire.dnd.domain.model

/** Provenance d'une fiche : traçabilité exigée par les règles du projet (jamais de donnée inventée). */
data class SourceReference(
    val name: String,
    val edition: String?,
    val url: String,
    val license: String,
    val retrievedOn: String
)
