package com.nuvio.app.features.player

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.languageid.LanguageIdentification
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device subtitle translation to Hindi.
 *
 * Source language is detected from each cue (with English as a safe fallback).
 * Translation models are cached for the lifetime of the player and may download
 * over Wi-Fi or mobile data because requireWifi() is intentionally not enabled.
 */
internal object HindiSubtitleTranslator {
    private const val TARGET_LANGUAGE = TranslateLanguage.HINDI
    private val conditions = DownloadConditions.Builder().build()
    private val languageIdentifier by lazy { LanguageIdentification.getClient() }
    private val translators = ConcurrentHashMap<String, Translator>()

    suspend fun translate(text: String): String {
        val sourceText = text.trim()
        if (sourceText.isEmpty()) return text

        val detectedTag = runCatching {
            identifyLanguage(sourceText)
        }.getOrNull()

        val sourceLanguage = detectedTag
            ?.takeIf { it != "und" }
            ?.let(TranslateLanguage::fromLanguageTag)
            ?: TranslateLanguage.ENGLISH

        if (sourceLanguage == TARGET_LANGUAGE) return text

        val translator = translators.getOrPut(sourceLanguage) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(sourceLanguage)
                    .setTargetLanguage(TARGET_LANGUAGE)
                    .build(),
            )
        }

        awaitTask { translator.downloadModelIfNeeded(conditions) }
        return awaitTask { translator.translate(sourceText) }
    }

    suspend fun prepareEnglishModel() {
        translatorFor(TranslateLanguage.ENGLISH).let { translator ->
            awaitTask { translator.downloadModelIfNeeded(conditions) }
        }
    }

    fun close() {
        translators.values.forEach { runCatching { it.close() } }
        translators.clear()
        runCatching { languageIdentifier.close() }
    }

    private fun translatorFor(sourceLanguage: String): Translator =
        translators.getOrPut(sourceLanguage) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(sourceLanguage)
                    .setTargetLanguage(TARGET_LANGUAGE)
                    .build(),
            )
        }

    private suspend fun identifyLanguage(text: String): String =
        awaitTask { languageIdentifier.identifyLanguage(text) }

    private suspend fun <T> awaitTask(
        start: () -> com.google.android.gms.tasks.Task<T>,
    ): T = suspendCancellableCoroutine { continuation ->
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
