package com.nuvio.app.features.settings

import androidx.compose.foundation.lazy.LazyListScope

internal actual fun LazyListScope.pluginsSettingsContent(
    onPlayTestResult: ((com.nuvio.app.features.plugins.PluginScraper, com.nuvio.app.features.plugins.PluginRuntimeResult) -> Unit)?,
) = Unit