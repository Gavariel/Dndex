package com.grimoire.dnd.data.repository

import com.grimoire.dnd.data.assetsource.CreatureAssetSource
import com.grimoire.dnd.data.assetsource.dto.CreatureDto
import com.grimoire.dnd.data.assetsource.dto.SourceDto

class FakeCreatureAssetSource(
    private val creatures: List<CreatureDto> = listOf(
        CreatureDto(
            id = "goblin",
            nameFr = "Gobelin",
            source = SourceDto(name = "SRD 5.2.1", url = "https://www.dndbeyond.com/srd", license = "CC BY 4.0", retrievedOn = "2026-07-15")
        ),
        CreatureDto(
            id = "troll",
            nameFr = "Troll",
            source = SourceDto(name = "SRD 5.2.1", url = "https://www.dndbeyond.com/srd", license = "CC BY 4.0", retrievedOn = "2026-07-15")
        )
    )
) : CreatureAssetSource {
    var loadCallCount = 0
        private set

    override suspend fun loadCreatures(): List<CreatureDto> {
        loadCallCount++
        return creatures
    }
}
