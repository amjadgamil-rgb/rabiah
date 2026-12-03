package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.FontSizePreference
import com.example.data.model.ThemePreference
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rabia_user_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val MUSHAF_FONT_SP = intPreferencesKey("mushaf_font_sp")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            language = runCatching {
                AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: AppLanguage.AR.name)
            }.getOrDefault(AppLanguage.AR),
            theme = runCatching {
                ThemePreference.valueOf(prefs[Keys.THEME] ?: ThemePreference.DARK.name)
            }.getOrDefault(ThemePreference.DARK),
            fontSize = runCatching {
                FontSizePreference.valueOf(prefs[Keys.FONT_SIZE] ?: FontSizePreference.NORMAL.name)
            }.getOrDefault(FontSizePreference.NORMAL),
            mushafFontSp = prefs[Keys.MUSHAF_FONT_SP] ?: 25
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setFontSize(size: FontSizePreference) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = size.name }
    }

    suspend fun setMushafFontSp(sp: Int) {
        context.dataStore.edit { it[Keys.MUSHAF_FONT_SP] = sp.coerceIn(18, 38) }
    }
}
