package com.example.spacetrack.translation

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException

private val Context.languageDataStore by preferencesDataStore(
    name = "language_settings"
)

class LanguageManager(context: Context) {

    private val appContext = context.applicationContext

    companion object {

        private val LANGUAGE_KEY =
            stringPreferencesKey("selected_language")

        const val ENGLISH = "en"

        const val KAZAKH = "kk"
    }

    // Сақталған тілді оқу
    val selectedLanguage: Flow<String> =
        appContext.languageDataStore.data

            .catch { exception ->

                if (exception is IOException) {

                    emit(emptyPreferences())

                } else {

                    throw exception
                }
            }

            .map { preferences ->

                preferences[LANGUAGE_KEY] ?: ENGLISH
            }

    // Таңдалған тілді сақтау
    suspend fun setLanguage(language: String) {

        if (language != ENGLISH && language != KAZAKH) {
            return
        }

        appContext.languageDataStore.edit { preferences ->

            preferences[LANGUAGE_KEY] = language
        }
    }
}