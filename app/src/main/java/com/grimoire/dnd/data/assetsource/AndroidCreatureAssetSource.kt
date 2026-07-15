package com.grimoire.dnd.data.assetsource

import android.content.Context
import android.util.Log
import com.grimoire.dnd.data.assetsource.dto.CreatureDto
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val ASSET_PATH = "creatures/creatures.json"
private const val TAG = "CreatureAssetSource"

/** Lit le jeu de données de démonstration embarqué dans les assets de l'application. */
class AndroidCreatureAssetSource @Inject constructor(
    @ApplicationContext private val context: Context
) : CreatureAssetSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun loadCreatures(): List<CreatureDto> = withContext(Dispatchers.IO) {
        val raw = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
        try {
            json.decodeFromString<List<CreatureDto>>(raw)
        } catch (error: SerializationException) {
            // Un jeu de données local corrompu ne doit jamais faire planter l'application :
            // le bestiaire démarre vide plutôt que de crasher, l'utilisateur voit un état vide.
            Log.e(TAG, "Jeu de données de démonstration illisible", error)
            emptyList()
        }
    }
}
