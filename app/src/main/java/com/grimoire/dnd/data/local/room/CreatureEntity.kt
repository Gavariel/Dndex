package com.grimoire.dnd.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cache local du catalogue de créatures. [payloadJson] conserve la fiche complète telle que
 * fournie par la source (voir CreatureDto) ; seuls [isFavorite] et [lastViewedAtEpochMillis]
 * sont un état propre à cet appareil, jamais issu d'une source externe.
 */
@Entity(tableName = "creatures")
data class CreatureEntity(
    @PrimaryKey val id: String,
    val payloadJson: String,
    val isFavorite: Boolean = false,
    val lastViewedAtEpochMillis: Long? = null
)
