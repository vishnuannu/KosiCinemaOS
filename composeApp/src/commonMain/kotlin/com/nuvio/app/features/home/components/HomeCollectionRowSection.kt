package com.nuvio.app.features.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.core.ui.NuvioCardDepthSurface
import com.nuvio.app.core.ui.LocalScreenActive
import com.nuvio.app.core.ui.NuvioShelfSection
import com.nuvio.app.core.ui.PosterLandscapeAspectRatio
import com.nuvio.app.core.ui.landscapePosterWidth
import com.nuvio.app.core.ui.nuvioCardDepth
import com.nuvio.app.core.ui.posterCardClickable
import com.nuvio.app.core.ui.rememberPosterCardStyleUiState
import com.nuvio.app.features.collection.Collection
import com.nuvio.app.features.collection.CollectionFolder
import com.nuvio.app.features.home.PosterShape

@Composable
fun HomeCollectionRowSection(
    collections: List<Collection>,
    modifier: Modifier = Modifier,
    sectionPadding: Dp? = null,
    animateGifs: Boolean = true,
    onFolderClick: ((collectionId: String, folderId: String) -> Unit)? = null,
) {
    val visibleCollections = collections.filter { it.folders.isNotEmpty() }
    if (visibleCollections.isEmpty()) return

    if (sectionPadding != null) {
        HomeCollectionRowSectionContent(
            collections = visibleCollections,
            modifier = modifier.fillMaxWidth(),
            sectionPadding = sectionPadding,
            animateGifs = animateGifs,
            onFolderClick = onFolderClick,
        )
    } else {
        BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
            HomeCollectionRowSectionContent(
                collections = visibleCollections,
                modifier = Modifier.fillMaxWidth(),
                sectionPadding = homeSectionHorizontalPaddingForWidth(maxWidth.value),
                animateGifs = animateGifs,
                onFolderClick = onFolderClick,
            )
        }
    }
}

@Composable
private fun HomeCollectionRowSectionContent(
    collections: List<Collection>,
    modifier: Modifier,
    sectionPadding: Dp,
    animateGifs: Boolean,
    onFolderClick: ((collectionId: String, folderId: String) -> Unit)?,
) {
    NuvioShelfSection(
        title = "Collections",
        entries = collections.flatMap { collection ->
            collection.folders.map { folder -> CollectionFolderEntry(collection, folder) }
        },
        modifier = modifier,
        headerHorizontalPadding = sectionPadding,
        rowContentPadding = PaddingValues(horizontal = sectionPadding),
        key = { entry -> "collection_${entry.collection.id}_folder_${entry.folder.id}" },
    ) { entry ->
        CollectionFolderCard(
            folder = entry.folder,
            animateGifs = animateGifs,
            onClick = onFolderClick?.let { { it(entry.collection.id, entry.folder.id) } },
        )
    }
}

private data class CollectionFolderEntry(
    val collection: Collection,
    val folder: CollectionFolder,
)

@Composable
private fun CollectionFolderCard(
    folder: CollectionFolder,
    modifier: Modifier = Modifier,
    animateGifs: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    // Home collection tiles stay compact regardless of the saved poster shape.
    // This keeps country collections aligned with the compact provider shelf.
    val posterCardStyle = rememberPosterCardStyleUiState()
    val cardWidth: Dp = 88.dp
    val aspectRatio = 1f
    val countryFlag = collectionFolderCountryFlag(folder)

    Column(
        modifier = modifier.width(cardWidth),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val shapeCorner = RoundedCornerShape(posterCardStyle.cornerRadiusDp.dp)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .nuvioCardDepth(
                    shape = shapeCorner,
                    surface = NuvioCardDepthSurface.Posters,
                ),
            shape = shapeCorner,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp,
            ),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = countryFlag,
                    fontSize = 36.sp,
                    textAlign = TextAlign.Center,
                )

                if (onClick != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .posterCardClickable(onClick = onClick, onLongClick = null),
                    )
                }
            }
        }

    }
}

private fun collectionFolderCountryFlag(folder: CollectionFolder): String {
    val configured = folder.coverEmoji?.trim().orEmpty()
    if (configured.isNotBlank()) return configured

    val identity = "${folder.title} ${folder.id}".lowercase()
    return when {
        "c-drama" in identity || "chinese" in identity || "china" in identity -> "🇨🇳"
        "k-drama" in identity || "korean" in identity || "korea" in identity -> "🇰🇷"
        "j-drama" in identity || "japanese" in identity || "japan" in identity -> "🇯🇵"
        "thai" in identity || "t-drama" in identity -> "🇹🇭"
        "turkish" in identity || "turkey" in identity -> "🇹🇷"
        "indian" in identity || "india" in identity || "hindi" in identity -> "🇮🇳"
        else -> "🎬"
    }
}
