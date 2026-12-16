package com.nuvio.app.features.plugins

import com.nuvio.app.features.player.PlayerLaunch
import com.nuvio.app.features.streams.StreamItem
import com.nuvio.app.features.streams.StreamSubtitle

/**
 * Maps a plugin result to the app's existing internal-player launch model.
 * ClearKey data is intentionally not forwarded until the player's DRM path is verified.
 */
fun PluginRuntimeResult.toPlayerLaunch(
    profileId: Int,
    pluginId: String,
    parentMetaId: String,
    parentMetaType: String,
    seasonNumber: Int? = null,
    episodeNumber: Int? = null,
): Result<PlayerLaunch> {
    val playableUrl = url.trim()
    if (!playableUrl.isHttpStreamUrl()) {
        return Result.failure(
            IllegalArgumentException("The provider returned an invalid HTTP(S) stream URL"),
        )
    }
    if (parentMetaId.isBlank() || parentMetaType.isBlank()) {
        return Result.failure(
            IllegalArgumentException("Media identity is required to open the internal player"),
        )
    }

    val mappedSubtitles = subtitles.orEmpty().mapNotNull { subtitle ->
        val subtitleUrl = subtitle.url.trim()
        if (!subtitleUrl.isHttpStreamUrl() || subtitle.language.isBlank()) {
            null
        } else {
            StreamSubtitle(
                url = subtitleUrl,
                language = subtitle.language.trim(),
                name = subtitle.name,
                headers = subtitle.headers,
            )
        }
    }

    val displayTitle = title.takeIf { it.isNotBlank() }
        ?: name?.takeIf { it.isNotBlank() }
        ?: "Plugin stream"
    val addonId = "addon:$pluginId"
    val stream = StreamItem(
        name = name?.takeIf { it.isNotBlank() } ?: displayTitle,
        title = displayTitle,
        description = quality,
        url = playableUrl,
        addonName = provider?.takeIf { it.isNotBlank() } ?: "Plugin provider",
        addonId = addonId,
        streamType = type,
        externalSubtitles = mappedSubtitles,
    )

    return Result.success(
        PlayerLaunch(
            profileId = profileId,
            title = displayTitle,
            sourceUrl = playableUrl,
            sourceHeaders = headers.orEmpty(),
            externalSubtitles = mappedSubtitles,
            streamType = type,
            seasonNumber = seasonNumber,
            episodeNumber = episodeNumber,
            streamTitle = name?.takeIf { it.isNotBlank() } ?: displayTitle,
            streamSubtitle = quality,
            providerName = provider?.takeIf { it.isNotBlank() } ?: "Plugin provider",
            providerAddonId = pluginId,
            contentType = parentMetaType,
            parentMetaId = parentMetaId,
            parentMetaType = parentMetaType,
            contentLanguage = language,
            stream = stream,
        ),
    )
}

private fun String.isHttpStreamUrl(): Boolean {
    val candidate = trim()
    if (!candidate.startsWith("https://", ignoreCase = true) &&
        !candidate.startsWith("http://", ignoreCase = true)
    ) return false

    val authority = candidate.substringAfter("://", "")
        .substringBefore('/')
        .substringBefore('?')
        .substringBefore('#')
    return authority.isNotBlank() && !authority.contains(' ')
}
