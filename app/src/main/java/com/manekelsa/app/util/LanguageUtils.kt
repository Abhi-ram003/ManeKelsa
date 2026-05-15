package com.manekelsa.app.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object LanguageUtils {
    private const val KANNADA = "kn"
    private const val ENGLISH = "en"

    fun toggleLanguage() {
        val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val next = if (current == KANNADA) ENGLISH else KANNADA
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }

    fun buttonText(): String {
        return if (AppCompatDelegate.getApplicationLocales().toLanguageTags() == KANNADA) {
            "English"
        } else {
            "ಕನ್ನಡ"
        }
    }
}
