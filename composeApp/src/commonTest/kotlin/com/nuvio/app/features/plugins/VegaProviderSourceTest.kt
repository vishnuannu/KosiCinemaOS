package com.nuvio.app.features.plugins

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class VegaProviderSourceTest {
    @Test
    fun `builds module urls from provider id`() {
        val provider = VegaProviderDescriptor(
            id = "vega",
            name = "VMovies",
            version = "2.52",
            icon = null,
            category = "global",
            enabledByDefault = true,
            hasSettings = true,
        )

        val urls = VegaProviderSource.moduleUrls(provider)
        assertEquals(
            "https://raw.githubusercontent.com/Zenda-Cross/vega-providers/main/dist/vega/stream.js",
            urls.stream,
        )
        assertEquals(
            "https://raw.githubusercontent.com/Zenda-Cross/vega-providers/main/dist/vega/posts.js",
            urls.posts,
        )
    }

    @Test
    fun `rejects path traversal provider ids`() {
        val provider = VegaProviderDescriptor(
            id = "../other",
            name = "Invalid",
            version = "1",
            icon = null,
            category = "global",
            enabledByDefault = true,
            hasSettings = false,
        )
        assertFailsWith<IllegalArgumentException> {
            VegaProviderSource.moduleUrls(provider)
        }
    }

    @Test
    fun `requires https manifest url`() {
        assertFailsWith<IllegalArgumentException> {
            VegaProviderSource.manifestUrl("http://example.com/manifest.json")
        }
    }
}
