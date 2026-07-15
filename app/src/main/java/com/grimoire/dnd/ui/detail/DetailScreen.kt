package com.grimoire.dnd.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.grimoire.dnd.R
import com.grimoire.dnd.domain.model.Creature
import com.grimoire.dnd.domain.model.Feature
import com.grimoire.dnd.domain.model.ImageReference
import com.grimoire.dnd.ui.common.CollapsibleSection
import com.grimoire.dnd.ui.common.CreatureImage
import com.grimoire.dnd.ui.common.ErrorState

@Composable
fun DetailRoute(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::toggleFavorite
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (uiState is DetailUiState.Success) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (uiState.creature.isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = stringResource(
                                    if (uiState.creature.isFavorite) R.string.detail_favorite_remove else R.string.detail_favorite_add
                                ),
                                tint = if (uiState.creature.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (uiState) {
                is DetailUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is DetailUiState.NotFound -> ErrorState(
                    message = stringResource(R.string.bestiary_empty_results),
                    modifier = Modifier.align(Alignment.Center)
                )
                is DetailUiState.Success -> CreatureDetailContent(uiState.creature)
            }
        }
    }
}

@Composable
private fun CreatureDetailContent(creature: Creature) {
    var zoomImage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        CreatureImage(
            image = creature.mainImage,
            contentDescription = stringResource(R.string.detail_image_content_description, creature.nameFr),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clickable { zoomImage = true }
        )

        Text(
            text = creature.nameFr,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 16.dp)
        )
        creature.nameOriginal?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val subtitle = listOfNotNull(
            creature.size?.displayName,
            listOfNotNull(creature.type, creature.subtype).joinToString(" — ").ifBlank { null },
            creature.alignment
        ).joinToString(" · ")
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        creature.challengeRating?.let { cr ->
            Text(
                text = "CR ${cr.label}" + (creature.experiencePoints?.let { " · $it XP" } ?: ""),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Text(
            text = stringResource(R.string.detail_source_label, creature.source.name),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )

        CollapsibleSection(title = stringResource(R.string.detail_section_stats)) {
            StatBlock(creature)
        }

        val sensesAndLanguages = creature.senses + creature.languages
        if (sensesAndLanguages.isNotEmpty()) {
            CollapsibleSection(title = stringResource(R.string.detail_section_senses), initiallyExpanded = false) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (creature.senses.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_senses), creature.senses.joinToString(", "))
                    if (creature.languages.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_languages), creature.languages.joinToString(", "))
                }
            }
        }

        val hasResistanceInfo = creature.damageVulnerabilities.isNotEmpty() ||
            creature.damageResistances.isNotEmpty() ||
            creature.damageImmunities.isNotEmpty() ||
            creature.conditionImmunities.isNotEmpty()
        if (hasResistanceInfo) {
            CollapsibleSection(title = stringResource(R.string.detail_section_resistances), initiallyExpanded = false) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (creature.damageVulnerabilities.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_vulnerabilities), creature.damageVulnerabilities.joinToString(", "))
                    if (creature.damageResistances.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_resistances), creature.damageResistances.joinToString(", "))
                    if (creature.damageImmunities.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_damage_immunities), creature.damageImmunities.joinToString(", "))
                    if (creature.conditionImmunities.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_condition_immunities), creature.conditionImmunities.joinToString(", "))
                }
            }
        }

        FeatureSection(stringResource(R.string.detail_section_traits), creature.traits)
        FeatureSection(stringResource(R.string.detail_section_actions), creature.actions)
        FeatureSection(stringResource(R.string.detail_section_reactions), creature.reactions)
        FeatureSection(stringResource(R.string.detail_section_legendary_actions), creature.legendaryActions)
        FeatureSection(stringResource(R.string.detail_section_lair_actions), creature.lairActions)

        if (!creature.description.isNullOrBlank() || !creature.lore.isNullOrBlank()) {
            CollapsibleSection(title = stringResource(R.string.detail_section_lore)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    creature.description?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                    creature.lore?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
                }
            }
        }

        if (creature.variants.isNotEmpty()) {
            Text(
                text = stringResource(R.string.detail_label_variants) + " : " + creature.variants.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        Box(modifier = Modifier.padding(bottom = 24.dp))
    }

    if (zoomImage) {
        ImageZoomDialog(image = creature.mainImage, contentDescription = creature.nameFr, onDismiss = { zoomImage = false })
    }
}

@Composable
private fun StatBlock(creature: Creature) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        creature.armorClass?.let { LabeledLine(stringResource(R.string.detail_label_ac), it.value.toString() + (it.note?.let { note -> " ($note)" } ?: "")) }
        creature.hitPoints?.let { LabeledLine(stringResource(R.string.detail_label_hp), it.average.toString() + (it.diceFormula?.let { f -> " ($f)" } ?: "")) }
        creature.speed?.let { speed ->
            val parts = listOfNotNull(
                speed.walk?.let { "$it pieds" },
                speed.fly?.let { "vol $it pieds" + if (speed.hover) " (stationnaire)" else "" },
                speed.swim?.let { "nage $it pieds" },
                speed.climb?.let { "escalade $it pieds" },
                speed.burrow?.let { "fouissement $it pieds" }
            )
            if (parts.isNotEmpty()) LabeledLine(stringResource(R.string.detail_label_speed), parts.joinToString(", "))
        }
        creature.abilityScores?.let { scores ->
            Text(
                text = "FOR ${scores.strength} · DEX ${scores.dexterity} · CON ${scores.constitution} · " +
                    "INT ${scores.intelligence} · SAG ${scores.wisdom} · CHA ${scores.charisma}",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        if (creature.savingThrows.isNotEmpty()) {
            LabeledLine(stringResource(R.string.detail_label_saving_throws), creature.savingThrows.joinToString(", ") { "${it.ability.displayName} ${formatModifier(it.modifier)}" })
        }
        if (creature.skills.isNotEmpty()) {
            LabeledLine(stringResource(R.string.detail_label_skills), creature.skills.joinToString(", ") { "${it.name} ${formatModifier(it.modifier)}" })
        }
    }
}

@Composable
private fun FeatureSection(title: String, features: List<Feature>) {
    if (features.isEmpty()) return
    CollapsibleSection(title = title) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            features.forEach { feature ->
                Column {
                    Text(text = feature.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = feature.description, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun LabeledLine(label: String, value: String) {
    Text(
        text = "$label : $value",
        style = MaterialTheme.typography.bodyLarge
    )
}

private fun formatModifier(modifier: Int): String = if (modifier >= 0) "+$modifier" else modifier.toString()

@Composable
private fun ImageZoomDialog(image: ImageReference, contentDescription: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.9f))
        ) {
            CreatureImage(
                image = image,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)) {
                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_back), tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
