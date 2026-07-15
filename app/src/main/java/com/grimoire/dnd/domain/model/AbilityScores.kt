package com.grimoire.dnd.domain.model

data class AbilityScores(
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int
) {
    fun modifierOf(score: Int): Int = Math.floorDiv(score - 10, 2)
}

enum class Ability(val displayName: String) {
    STRENGTH("Force"),
    DEXTERITY("Dextérité"),
    CONSTITUTION("Constitution"),
    INTELLIGENCE("Intelligence"),
    WISDOM("Sagesse"),
    CHARISMA("Charisme")
}

data class SavingThrow(val ability: Ability, val modifier: Int)

data class Skill(val name: String, val modifier: Int)
