package com.nuvio.app.features.home

import com.nuvio.app.core.i18n.localizedMediaTypeLabel
import com.nuvio.app.features.addons.AddonCatalog
import com.nuvio.app.features.addons.AddonManifest
import com.nuvio.app.features.addons.ManagedAddon
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.addons.withoutBuiltInCatalogAddons
import com.nuvio.app.features.servers.ServerCatalog

data class HomeCatalogDefinition(
    val key: String,
    val defaultTitle: String,
    val catalogName: String,
    val addonName: String,
    val manifestUrl: String,
    val type: String,
    val catalogId: String,
    val supportsPagination: Boolean,
    val descriptorSignature: String,
    val serverConnectionId: String? = null,
    val genre: String? = null,
) {
    val cacheKey: String
        get() = "$key|$descriptorSignature"

    fun titleFor(showCatalogType: Boolean): String =
        if (showCatalogType) defaultTitle else catalogName
}

/** Tracks addon changes for collection/source refreshes, not for Home catalogue rows. */
fun buildAddonCatalogRefreshSignature(addons: List<ManagedAddon>): List<String> =
    addons.enabledAddons().withoutBuiltInCatalogAddons().map { addon ->
        val signature = CatalogDescriptorSignature()
        signature.addAddon(addon)
        addon.manifest?.let { manifest ->
            signature.addManifest(manifest)
            manifest.catalogs.forEach(signature::addCatalog)
        }
        signature.value()
    }.sorted()

/** Home discovery uses a built-in catalogue; installed addons remain available to playback. */
fun buildHomeCatalogDefinitions(_addons: List<ManagedAddon>): List<HomeCatalogDefinition> =
    buildNativeCatalogDefinitions() + ServerCatalog.homeDefinitions()

private const val NATIVE_CINEMETA_MANIFEST_URL = "https://v3-cinemeta.strem.io/manifest.json"
private const val NATIVE_CATALOG_SIGNATURE = "native-cinemeta-v1"

private val NATIVE_HOME_GENRES = listOf(
    "Action", "Comedy", "Horror", "Sci-Fi", "Animation", "Documentary", "Thriller", "Romance",
)

private fun buildNativeCatalogDefinitions(): List<HomeCatalogDefinition> = buildList {
    add(nativeDefinition("movie", "top", "Popular Movies"))
    add(nativeDefinition("series", "top", "Popular Series"))
    NATIVE_HOME_GENRES.forEach { genre ->
        add(nativeDefinition("movie", "top", "$genre Movies", genre))
        add(nativeDefinition("series", "top", "$genre Series", genre))
    }
}

private fun nativeDefinition(
    type: String,
    catalogId: String,
    title: String,
    genre: String? = null,
): HomeCatalogDefinition {
    val key = buildString {
        append("native:cinemeta:")
        append(type)
        append(':')
        append(catalogId)
        genre?.let { append(':'); append(it.lowercase().replace(' ', '-')) }
    }
    return HomeCatalogDefinition(
        key = key,
        defaultTitle = title,
        catalogName = title,
        addonName = "KosiCinemaOS",
        manifestUrl = NATIVE_CINEMETA_MANIFEST_URL,
        type = type,
        catalogId = catalogId,
        supportsPagination = true,
        descriptorSignature = "$NATIVE_CATALOG_SIGNATURE:$type:$catalogId:${genre.orEmpty()}",
        genre = genre,
    )
}

private class CatalogDescriptorSignature {
    private var hash = -3750763034362895579L
    fun add(value: String?) {
        val text = value.orEmpty()
        mix(text.length)
        text.forEach { character -> mix(character.code) }
    }
    fun add(value: Boolean) { mix(if (value) 1 else 0) }
    fun add(value: Int?) { mix(value ?: Int.MIN_VALUE) }
    fun addAddon(addon: ManagedAddon) {
        add(addon.userSetName); add(addon.enabled); add(addon.isRefreshing)
        add(addon.errorMessage); add(addon.manifestUrl)
    }
    fun addManifest(manifest: AddonManifest) {
        add(manifest.id); add(manifest.name); add(manifest.version); add(manifest.description)
        add(manifest.logoUrl); add(manifest.transportUrl)
        manifest.types.forEach(::add); manifest.idPrefixes.forEach(::add)
        manifest.resources.forEach { resource ->
            add(resource.name); resource.types.forEach(::add); resource.idPrefixes.forEach(::add)
        }
        add(manifest.behaviorHints.configurable); add(manifest.behaviorHints.configurationRequired)
        add(manifest.behaviorHints.adult); add(manifest.behaviorHints.p2p)
    }
    fun addCatalog(catalog: AddonCatalog) {
        add(catalog.type); add(catalog.id); add(catalog.name)
        add(catalog.extra.any { it.name.equals("skip", ignoreCase = true) })
        catalog.extra.forEach { extra ->
            add(extra.name); add(extra.isRequired); extra.options.forEach(::add); add(extra.optionsLimit)
        }
    }
    fun value(): String = hash.toULong().toString(16)
    private fun mix(value: Int) { hash = (hash xor value.toLong()) * 1099511628211L }
}

internal fun String.displayLabel(): String = localizedMediaTypeLabel(this)