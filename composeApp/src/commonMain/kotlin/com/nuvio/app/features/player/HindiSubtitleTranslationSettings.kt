package com.nuvio.app.features.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Shared player toggle for live Hindi subtitle translation. */
internal object HindiSubtitleTranslationSettings {
    var enabled by mutableStateOf(false)
}
