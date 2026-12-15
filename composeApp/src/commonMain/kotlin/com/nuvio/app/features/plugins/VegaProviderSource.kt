package com.nuvio.app.features.plugins

/**
 * Remote source layout for Zenda-Cross/vega-providers.
 *
 * Vega providers are split into independent CommonJS bundles. These URLs are
 * intentionally kept separate from CinemaOS scraper execution until the
 * providerContext/axios/cheerio contract is bridged and verified.
 */
internal object VegaProviderSource {
    const val DEFAULT_MANIFEST_URL =
        "https://raw.githubusercontent.com/Zenda-Cross/vega-providers/main/manifest.json"

    private const val RAW_ROOT =
        "https://raw.githubusercontent.com/Zenda-Cross/vega-providers/main"

    fun moduleUrls(provider: VegaProviderDescriptor): VegaProviderModuleUrls {
        val id = provider.id.trim()
        require(id.isNotEmpty()) { "Vega provider id cannot be blank" }
        require(!id.contains("..") && !id.contains('/') && !id.contains('\\')) {
            "Invalid Vega provider id"
        }
        val root = "$RAW_ROOT/dist/$id"
        return VegaProviderModuleUrls(
            catalog = "$root/catalog.js",
            posts = "$root/posts.js",
            meta = "$root/meta.js",
            episodes = "$root/episodes.js",
            stream = "$root/stream.js",
            settings = "$root/settings.js",
        )
    }

    fun manifestUrl(repositoryUrl: String = DEFAULT_MANIFEST_URL): String {
        val value = repositoryUrl.trim()
        require(value.startsWith("https://")) { "Vega manifest must use HTTPS" }
        return value
    }
}

internal data class VegaProviderModuleUrls(
    val catalog: String,
    val posts: String,
    val meta: String,
    val episodes: String,
    val stream: String,
    val settings: String,
)
