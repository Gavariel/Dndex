package com.grimoire.dnd.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import com.grimoire.dnd.R
import com.grimoire.dnd.domain.model.ImageReference

/**
 * Affiche l'illustration d'une créature depuis sa source (URL distante ou asset local),
 * avec repli systématique sur un remplacement local si l'image est absente ou ne charge pas.
 */
@Composable
fun CreatureImage(
    image: ImageReference,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val placeholder = painterResource(R.drawable.ic_creature_placeholder)
    when (image) {
        is ImageReference.Remote -> Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = image.url,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder
            )
        }

        is ImageReference.Local -> Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = "file:///android_asset/${image.assetPath}",
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder
            )
        }

        ImageReference.None -> Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = placeholder,
                contentDescription = contentDescription
            )
        }
    }
}
