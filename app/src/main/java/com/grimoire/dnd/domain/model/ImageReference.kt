package com.grimoire.dnd.domain.model

/**
 * Provenance d'une illustration. L'UI ne sait jamais si une image vient d'une URL distante,
 * d'un asset local ou n'existe pas : elle affiche systématiquement un remplacement pour [None].
 */
sealed interface ImageReference {
    data class Remote(val url: String, val attribution: ImageAttribution?) : ImageReference
    data class Local(val assetPath: String) : ImageReference
    data object None : ImageReference
}

/** Conserve la provenance légale d'une image chargée depuis une source distante. */
data class ImageAttribution(
    val author: String?,
    val sourceName: String,
    val sourceUrl: String,
    val license: String
)
