package com.nuvio.app.features.settings

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import com.nuvio.app.features.plugins.PluginsSettingsPageContent
import com.nuvio.app.features.plugins.PluginRuntimeResult
import com.nuvio.app.features.plugins.PluginScraper

internal actual fun LazyListScope.pluginsSettingsContent(
    onPlayTestResult: ((PluginScraper, PluginRuntimeResult) -> Unit)?,
) {
    item {
        PluginsSettingsPageContent(
            modifier = Modifier.fillMaxWidth(),
            onPlayTestResult = onPlayTestResult,
        )
    }
}
