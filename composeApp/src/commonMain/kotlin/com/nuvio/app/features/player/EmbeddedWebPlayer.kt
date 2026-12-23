package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Isolated embedded-player surface for third-party provider plugins.
 * Native Media3 playback remains the default for normal streams.
 */
@Composable
internal expect fun EmbeddedWebPlayer(
    url: String,
    providerName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
)
