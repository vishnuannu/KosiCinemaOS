package com.nuvio.app.features.plugins

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Reads the legacy Vega provider index used by Zenda-Cross.
 *
 * This is deliberately a metadata adapter only: Vega's catalog/posts/meta/episodes/stream
 * modules are not CinemaOS getStreams scrapers and must not be executed as if they were.
 * A runtime bridge can consume these descriptors after the module contract is adapted.
 */
internal object VegaManifestAdapter {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(payload: String): List<VegaProviderDescriptor> {
        val entries = json.decodeFromString<List<VegaManifestEntry>>(payload)
        return entries
            .filter { it.value.isNotBlank() && it.displayName.isNotBlank() }
            .distinctBy { it.value }
            .map { entry ->
                VegaProviderDescriptor(
                    id = entry.value,
                    name = entry.displayName,
                    version = entry.version,
                    icon = entry.icon.takeIf(String::isNotBlank),
                    category = entry.type,
                    enabledByDefault = !entry.disabled,
                    hasSettings = entry.hasSettings,
                )
            }
    }
}

@Serializable
private data class VegaManifestEntry(
    @SerialName("display_name") val displayName: String = "",
    val value: String = "",
    val version: String = "",
    val icon: String = "",
    val type: String = "global",
    val disabled: Boolean = false,
    val hasSettings: Boolean = false,
)

/** Normalized metadata shared by the future Vega-to-CinemaOS runtime bridge. */
internal data class VegaProviderDescriptor(
    val id: String,
    val name: String,
    val version: String,
    val icon: String?,
    val category: String,
    val enabledByDefault: Boolean,
    val hasSettings: Boolean,
) {
    val supportedTypes: List<String>
        get() = when (category.lowercase()) {
            "anime" -> listOf("anime", "tv")
            "asian", "asiandrama", "korean", "japanese", "chinese" -> listOf("tv")
            else -> listOf("movie", "tv")
        }
}
