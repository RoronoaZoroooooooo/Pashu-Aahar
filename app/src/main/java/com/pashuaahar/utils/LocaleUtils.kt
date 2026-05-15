package com.pashuaahar.utils

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import java.util.Locale

object LocaleUtils {
    const val ENGLISH = "en"
    const val KANNADA = "kn"
    private const val PREFS_NAME = "language_preferences"
    private const val KEY_LANGUAGE = "selected_language"
    private const val KEY_GUEST_SESSION = "guest_session"

    fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSavedLanguage(context: Context): String? =
        preferences(context).getString(KEY_LANGUAGE, null)

    fun saveLanguage(context: Context, languageCode: String) {
        preferences(context).edit().putString(KEY_LANGUAGE, languageCode).apply()
    }

    fun isGuestSession(context: Context): Boolean =
        preferences(context).getBoolean(KEY_GUEST_SESSION, false)

    fun setGuestSession(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_GUEST_SESSION, enabled).apply()
    }

    fun localizedContext(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }
}
