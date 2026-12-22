package com.nuvio.app.features.streams

enum class StreamAutoPlayMode {
    MANUAL,
    FIRST_STREAM,
    REGEX_MATCH,
}

enum class StreamAutoPlaySource {
    ALL_SOURCES,
    INSTALLED_ADDONS_ONLY,
    ENABLED_PLUGINS_ONLY,
}

enum class StreamQualityPriority(val label: String) {
    LOW_TO_HIGH("Lower quality → Higher quality"),
    HIGH_TO_LOW("Higher quality → Lower quality"),
}
