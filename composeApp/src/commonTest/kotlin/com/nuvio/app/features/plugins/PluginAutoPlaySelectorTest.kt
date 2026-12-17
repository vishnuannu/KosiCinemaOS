package com.nuvio.app.features.plugins

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PluginAutoPlaySelectorTest {
    private fun result(
        url: String,
        language: String?,
        quality: String?,
    ) = PluginRuntimeResult(
        title = "test",
        url = url,
        language = language,
        quality = quality,
    )

    @Test
    fun hindiWinsEvenWhenItsQualityIsHigher() {
        val hindi = result("https://example.com/hindi.mp4", "Hindi", "4K")
        val english = result("https://example.com/english.mp4", "English", "360p")
        assertEquals(hindi, selectAutoPlayResult(listOf(english, hindi)))
    }

    @Test
    fun lowerQualityWinsWithinTheSameLanguage() {
        val high = result("https://example.com/1080.mp4", "Hindi", "1080p")
        val low = result("https://example.com/480.mp4", "Hindi", "480p")
        assertEquals(low, selectAutoPlayResult(listOf(high, low)))
    }

    @Test
    fun languageFallbackUsesConfiguredOrder() {
        val chinese = result("https://example.com/zh.mp4", "Chinese", "360p")
        val japanese = result("https://example.com/ja.mp4", "Japanese", "720p")
        val english = result("https://example.com/en.mp4", "English", "1080p")
        assertEquals(english, selectAutoPlayResult(listOf(chinese, japanese, english)))
    }

    @Test
    fun languageCodesAreRecognized() {
        val hindi = result("https://example.com/hi.mp4", "hi", "720p")
        val english = result("https://example.com/en.mp4", "en", "360p")
        assertEquals(hindi, selectAutoPlayResult(listOf(english, hindi)))
    }

    @Test
    fun multiAudioIsNotAssumedToBeHindi() {
        val multi = result("https://example.com/multi.mp4", "Multi-audio", "360p")
        val english = result("https://example.com/en.mp4", "English", "1080p")
        assertEquals(english, selectAutoPlayResult(listOf(multi, english)))
    }

    @Test
    fun unknownQualityRanksAfterKnownQuality() {
        val adaptive = result("https://example.com/adaptive.m3u8", "Hindi", "Adaptive")
        val known = result("https://example.com/720.mp4", "Hindi", "720p")
        assertEquals(known, selectAutoPlayResult(listOf(adaptive, known)))
    }

    @Test
    fun invalidUrlsAreIgnored() {
        val invalid = result("magnet:?xt=urn:btih:abc", "Hindi", "360p")
        val valid = result("https://example.com/valid.mp4", "English", "720p")
        assertEquals(valid, selectAutoPlayResult(listOf(invalid, valid)))
    }

    @Test
    fun noUsableResultsReturnsNull() {
        assertNull(selectAutoPlayResult(emptyList()))
        assertNull(
            selectAutoPlayResult(
                listOf(result(" ", "Hindi", "360p")),
            ),
        )
    }
}
