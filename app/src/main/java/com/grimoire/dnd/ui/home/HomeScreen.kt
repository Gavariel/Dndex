package com.grimoire.dnd.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grimoire.dnd.R
import com.grimoire.dnd.domain.model.CreatureSummary
import com.grimoire.dnd.ui.common.CreatureCard
import com.grimoire.dnd.ui.common.CreatureImage

@Composable
fun HomeRoute(
    onOpenCreature: (String) -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeScreen(
        uiState = uiState,
        onOpenCreature = onOpenCreature,
        onOpenBestiary = onOpenBestiary,
        onOpenSettings = onOpenSettings,
        onToggleFavorite = viewModel::toggleFavorite,
        onRandomCreature = { viewModel.pickRandomCreatureId()?.let(onOpenCreature) }
    )
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onOpenCreature: (String) -> Unit,
    onOpenBestiary: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRandomCreature: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineMedium) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.cd_settings))
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(modifier = Modifier.padding(top = 12.dp)) {
                SearchBarPlaceholder(onClick = onOpenBestiary)
            }

            if (!uiState.hasAnyCreatures) {
                Text(
                    text = stringResource(R.string.bestiary_empty_results),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            uiState.featured?.let { featured ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle(stringResource(R.string.home_section_featured))
                    FeaturedCreatureCard(
                        creature = featured,
                        onClick = { onOpenCreature(featured.id) },
                        onToggleFavorite = { onToggleFavorite(featured.id) }
                    )
                }
            }

            Button(onClick = onRandomCreature, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                Text(
                    text = stringResource(R.string.home_section_random_action),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            HomeCarouselSection(
                title = stringResource(R.string.home_section_favorites),
                creatures = uiState.favorites,
                emptyMessage = stringResource(R.string.home_empty_favorites),
                onOpenCreature = onOpenCreature,
                onToggleFavorite = onToggleFavorite
            )

            HomeCarouselSection(
                title = stringResource(R.string.home_section_recent),
                creatures = uiState.recent,
                emptyMessage = stringResource(R.string.home_empty_recent),
                onOpenCreature = onOpenCreature,
                onToggleFavorite = onToggleFavorite
            )

            OutlinedButton(onClick = onOpenBestiary, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_open_bestiary))
            }

            Text(
                text = stringResource(R.string.home_upcoming_categories),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun SearchBarPlaceholder(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.cd_search))
            Text(
                text = stringResource(R.string.home_search_placeholder),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FeaturedCreatureCard(
    creature: CreatureSummary,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    CreatureCard(
        creature = creature,
        onClick = onClick,
        onToggleFavorite = onToggleFavorite,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun HomeCarouselSection(
    title: String,
    creatures: List<CreatureSummary>,
    emptyMessage: String,
    onOpenCreature: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(title)
        if (creatures.isEmpty()) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(creatures, key = { it.id }) { creature ->
                    Box(modifier = Modifier.size(140.dp)) {
                        CreatureThumbnail(
                            creature = creature,
                            onClick = { onOpenCreature(creature.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatureThumbnail(creature: CreatureSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            CreatureImage(
                image = creature.mainImage,
                contentDescription = creature.nameFr,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            Text(
                text = creature.nameFr,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            )
        }
    }
}
