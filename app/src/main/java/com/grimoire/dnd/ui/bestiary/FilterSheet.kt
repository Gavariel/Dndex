package com.grimoire.dnd.ui.bestiary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.grimoire.dnd.R
import com.grimoire.dnd.domain.model.ChallengeRating
import com.grimoire.dnd.domain.model.CreatureFilter
import com.grimoire.dnd.domain.model.CreatureSize
import com.grimoire.dnd.domain.model.FilterOptions

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    currentFilter: CreatureFilter,
    filterOptions: FilterOptions,
    onApply: (CreatureFilter) -> Unit,
    onDismiss: () -> Unit
) {
    var types by remember { mutableStateOf(currentFilter.types) }
    var sizes by remember { mutableStateOf(currentFilter.sizes) }
    var environments by remember { mutableStateOf(currentFilter.environments) }
    var alignments by remember { mutableStateOf(currentFilter.alignments) }
    var sources by remember { mutableStateOf(currentFilter.sources) }
    var favoritesOnly by remember { mutableStateOf(currentFilter.favoritesOnly) }
    var selectedCr by remember {
        mutableStateOf(
            filterOptions.challengeRatings.filter {
                (currentFilter.minChallengeRating == null || it.value >= currentFilter.minChallengeRating) &&
                    (currentFilter.maxChallengeRating == null || it.value <= currentFilter.maxChallengeRating)
            }.toSet().takeIf { currentFilter.minChallengeRating != null || currentFilter.maxChallengeRating != null } ?: emptySet()
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.bestiary_filters), style = MaterialTheme.typography.headlineMedium)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = favoritesOnly, onCheckedChange = { favoritesOnly = it })
                Text(stringResource(R.string.bestiary_filter_favorites_only))
            }

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_type),
                options = filterOptions.types,
                selected = types,
                optionLabel = { it },
                onToggle = { option -> types = types.toggle(option) }
            )

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_size),
                options = filterOptions.sizes,
                selected = sizes,
                optionLabel = { it.displayName },
                onToggle = { option -> sizes = sizes.toggle(option) }
            )

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_challenge_rating),
                options = filterOptions.challengeRatings,
                selected = selectedCr,
                optionLabel = { it.label },
                onToggle = { option -> selectedCr = selectedCr.toggle(option) }
            )

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_environment),
                options = filterOptions.environments,
                selected = environments,
                optionLabel = { it },
                onToggle = { option -> environments = environments.toggle(option) }
            )

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_alignment),
                options = filterOptions.alignments,
                selected = alignments,
                optionLabel = { it },
                onToggle = { option -> alignments = alignments.toggle(option) }
            )

            FilterChipGroup(
                label = stringResource(R.string.bestiary_filter_source),
                options = filterOptions.sources,
                selected = sources,
                optionLabel = { it },
                onToggle = { option -> sources = sources.toggle(option) }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        types = emptySet(); sizes = emptySet(); environments = emptySet()
                        alignments = emptySet(); sources = emptySet(); favoritesOnly = false; selectedCr = emptySet()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.bestiary_filters_reset))
                }
                Button(
                    onClick = {
                        onApply(
                            CreatureFilter(
                                types = types,
                                sizes = sizes,
                                minChallengeRating = selectedCr.minOfOrNull { it.value },
                                maxChallengeRating = selectedCr.maxOfOrNull { it.value },
                                environments = environments,
                                alignments = alignments,
                                sources = sources,
                                favoritesOnly = favoritesOnly
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.bestiary_filters_apply))
                }
            }
        }
    }
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value

@Composable
private fun <T> FilterChipGroup(
    label: String,
    options: List<T>,
    selected: Set<T>,
    optionLabel: (T) -> String,
    onToggle: (T) -> Unit
) {
    if (options.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option in selected,
                    onClick = { onToggle(option) },
                    label = { Text(optionLabel(option)) }
                )
            }
        }
    }
}
