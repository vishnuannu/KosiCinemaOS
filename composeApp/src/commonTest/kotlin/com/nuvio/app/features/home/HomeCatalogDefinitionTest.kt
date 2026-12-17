package com.nuvio.app.features.home

import com.nuvio.app.features.addons.AddonManifest
import com.nuvio.app.features.addons.AddonResource
import com.nuvio.app.features.addons.ManagedAddon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class HomeCatalogDefinitionTest {
    private val definition = HomeCatalogDefinition(
        key = "addon:movie:popular",
        defaultTitle = "Popular - Movie",
        catalogName = "Popular",
        addonName = "Addon",
        manifestUrl = "https://example.com/manifest.json",
        type = "movie",
        catalogId = "popular",
        supportsPagination = true,
        descriptorSignature = "signature",
    )

    @Test
    fun `shows the type suffix by default`() {
        assertEquals("Popular - Movie", definition.titleFor(showCatalogType = true))
    }

    @Test
    fun `omits the type suffix when disabled`() {
        assertEquals("Popular", definition.titleFor(showCatalogType = false))
    }

    @Test
    fun `addon refresh signature tracks unresolved terminal and loaded manifest states`() {
        val pendingAddon = ManagedAddon(
            manifestUrl = "https://example.test/manifest.json",
            isRefreshing = true,
        )
        val failedAddon = pendingAddon.copy(
            isRefreshing = false,
            errorMessage = "Timed out",
        )
        val loadedAddon = pendingAddon.copy(
            manifest = AddonManifest(
                id = "addon",
                name = "Addon",
                description = "",
                version = "1.0.0",
                resources = listOf(AddonResource(name = "meta", types = listOf("movie"))),
                types = listOf("movie"),
                catalogs = emptyList(),
                transportUrl = pendingAddon.manifestUrl,
            ),
            isRefreshing = false,
        )

        val pendingSignature = buildAddonCatalogRefreshSignature(listOf(pendingAddon))
        val failedSignature = buildAddonCatalogRefreshSignature(listOf(failedAddon))
        val loadedSignature = buildAddonCatalogRefreshSignature(listOf(loadedAddon))

        assertTrue(pendingSignature.isNotEmpty())
        assertNotEquals(pendingSignature, failedSignature)
        assertNotEquals(pendingSignature, loadedSignature)
        assertNotEquals(failedSignature, loadedSignature)
    }

    @Test
    fun `home catalogue uses enabled installed addon catalogs`() {
        val installedAddon = ManagedAddon(
            manifestUrl = "https://addon.example/manifest.json",
            manifest = AddonManifest(
                id = "installed.catalogue",
                name = "Installed Catalogue",
                description = "",
                version = "1.0.0",
                resources = listOf(AddonResource(name = "meta", types = listOf("movie", "series"))),
                types = listOf("movie", "series"),
                catalogs = listOf(
                    com.nuvio.app.features.addons.AddonCatalog(
                        type = "movie",
                        id = "popular",
                        name = "Popular Movies",
                    ),
                    com.nuvio.app.features.addons.AddonCatalog(
                        type = "series",
                        id = "trending",
                        name = "Trending Series",
                    ),
                ),
                transportUrl = "https://addon.example/manifest.json",
            ),
        )

        val definitions = buildHomeCatalogDefinitions(listOf(installedAddon))

        assertTrue(definitions.any {
            it.manifestUrl == installedAddon.manifestUrl &&
                it.type == "movie" && it.catalogId == "popular"
        })
        assertTrue(definitions.any {
            it.manifestUrl == installedAddon.manifestUrl &&
                it.type == "series" && it.catalogId == "trending"
        })
        assertFalse(definitions.any { it.manifestUrl == "https://v3-cinemeta.strem.io/manifest.json" })
    }
}
