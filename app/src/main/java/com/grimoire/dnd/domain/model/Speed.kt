package com.grimoire.dnd.domain.model

/** Valeurs en pieds, unité d'origine de la source : aucune conversion n'est inventée. Non nulles uniquement si le mode de déplacement existe. */
data class Speed(
    val walk: Int?,
    val fly: Int?,
    val swim: Int?,
    val climb: Int?,
    val burrow: Int?,
    val hover: Boolean = false
)

data class ArmorClass(
    val value: Int,
    val note: String?
)

data class HitPoints(
    val average: Int,
    val diceFormula: String?
)
