package com.nuvio.app.features.player

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device subtitle translation.
 *
 * The model download deliberately does not call requireWifi(), so Google ML Kit may
 * download the Hindi model over either Wi-Fi or mobile data.
 */
internal object HindiSubtitleTranslator {
    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH)
        .setTargetLanguage(com.google.mlkit.nl.translate.TranslateLanguage.HINDI)
        .build()

    private val translator: Translator by lazy { Translation.getClient(options) }

    suspend fun prepare() {
        awaitTask {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
        }
    }

    suspend fun translate(text: String): String {
        if (text.isBlank()) return text
        prepare()
        return awaitTask { translator.translate(text) }
    }

    fun close() {
        translator.close()
    }

    private suspend fun <T> awaitTask(start: () -> com.google.android.gms.tasks.Task<T>): T =
        suspendCancellableCoroutine { continuation ->
            try {
                start()
                    .addOnSuccessListener { result ->
                        if (continuation.isActive) continuation.resume(result)
                    }
                    .addOnFailureListener { error ->
                        if (continuation.isActive) continuation.resumeWithException(error)
                    }
            } catch (error: Throwable) {
                if (continuation.isActive) continuation.resumeWithException(error)
            }
        }
}
