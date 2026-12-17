package com.nuvio.app.features.plugins

/**
 * Language priority for plugin auto-play. A language is ranked only when the
 * plugin explicitly identifies it; multi-audio and unknown labels are not inferred.
 */
private val PLUGIN_LANGUAGE_PRIORITY = listOf("hindi", "english", "korean", "japanese", "chinese")

private fun pluginLanguageRank(raw: String?): Int {
    val normalized = when (raw?.trim()?.lowercase()) {
        "hi", "hindi" -> "hindi"
        "en", "english" -> "english"
        "ko", "korean" -> "korean"
        "ja", "japanese" -> "japanese"
        "zh", "chinese" -> "chinese"
        else -> null
    }
    return normalized?.let(PLUGIN_LANGUAGE_PRIORITY::indexOf) ?: PLUGIN_LANGUAGE_PRIORITY.size
}

/** Returns the numeric vertical resolution, or null for an unknown quality label. */
private fun pluginQualityHeight(raw: String?): Int? {
    val value = raw?.trim()?.lowercase() ?: return null
    if (value == "4k") return 2160
    val match = Regex("""(\d{3,4})p""").find(value) ?: return null
    return match.groupValues[1].toIntOrNull()
}

private fun pluginQualityRank(raw: String?): Int =
    pluginQualityHeight(raw) ?: Int.MAX_VALUE

private fun isUsablePluginStreamUrl(url: String): Boolean {
    val candidate = url.trim()
    if (!candidate.startsWith("https://", ignoreCase = true) &&
        !candidate.startsWith("http://", ignoreCase = true)
    ) return false

    val authority = candidate.substringAfter("://", "")
        .substringBefore('/')
        .substringBefore('?')
        .substringBefore('#')
    return authority.isNotBlank() && !authority.contains(' ')
}

/**
 * Selects the fastest-starting preferred plugin result:
 * explicit language priority first, then lower known resolution, then original order.
 * Unknown language/quality labels sort after recognized values.
 */
fun selectAutoPlayResult(results: List<PluginRuntimeResult>): PluginRuntimeResult? =
    results.asSequence()
        .filter { isUsablePluginStreamUrl(it.url) }
        .sortedWith(
            compareBy<PluginRuntimeResult> { pluginLanguageRank(it.language) }
                .thenBy { pluginQualityRank(it.quality) },
        )
        .firstOrNull()
