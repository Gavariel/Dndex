package com.grimoire.dnd.domain.model

/** Un trait, une action, une réaction ou une action légendaire/de repaire : toujours nom + texte. */
data class Feature(
    val name: String,
    val description: String
)
