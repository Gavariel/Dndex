package com.grimoire.dnd.domain.model

/** Ordre déclaré volontairement croissant : permet le tri "par taille" sans table de correspondance. */
enum class CreatureSize(val displayName: String) {
    FINE("Fine"),
    PETITE("Petite"),
    MOYENNE("Moyenne"),
    GRANDE("Grande"),
    TRES_GRANDE("Très grande"),
    GIGANTESQUE("Gigantesque")
}
