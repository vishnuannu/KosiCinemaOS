package com.nuvio.app.features.plugins

import kotlin.test.Test
import kotlin.test.assertEquals

class VegaManifestAdapterTest {
    @Test
    fun `parses Vega snake case manifest and preserves provider metadata`() {
        val manifest = """
            [
              {
                "display_name": "VMovies",
                "value": "vega",
                "version": "2.52",
                "icon": "https://example.org/vega.png",
                "type": "global",
                "disabled": false,
                "hasSettings": true
              },
              {
                "display_name": "DramaCool",
                "value": "dramacool",
                "version": "1.4",
                "type": "asian",
                "disabled": true
              }
            ]
        """.trimIndent()

        val providers = VegaManifestAdapter.parse(manifest)

        assertEquals(2, providers.size)
        assertEquals("VMovies", providers[0].name)
        assertEquals("vega", providers[0].id)
        assertEquals("2.52", providers[0].version)
        assertEquals("https://example.org/vega.png", providers[0].icon)
        assertEquals(true, providers[0].enabledByDefault)
        assertEquals(true, providers[0].hasSettings)
        assertEquals("DramaCool", providers[1].name)
        assertEquals(false, providers[1].enabledByDefault)
        assertEquals(listOf("tv"), providers[1].supportedTypes)
    }

    @Test
    fun `filters invalid entries and duplicate ids`() {
        val manifest = """
            [
              {"display_name":"First","value":"same","version":"1"},
              {"display_name":"Duplicate","value":"same","version":"2"},
              {"display_name":"Missing id","value":"","version":"1"}
            ]
        """.trimIndent()

        val providers = VegaManifestAdapter.parse(manifest)

        assertEquals(1, providers.size)
        assertEquals("First", providers.single().name)
    }
}
