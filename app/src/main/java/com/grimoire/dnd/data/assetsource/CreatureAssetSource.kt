package com.grimoire.dnd.data.assetsource

import com.grimoire.dnd.data.assetsource.dto.CreatureDto

/** Charge le jeu de données de démonstration. Interface pure pour permettre un faux dans les tests du repository. */
interface CreatureAssetSource {
    suspend fun loadCreatures(): List<CreatureDto>
}
