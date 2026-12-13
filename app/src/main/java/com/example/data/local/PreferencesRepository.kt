package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.BibleLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bible_settings")

data class UserSettings(
    val language: BibleLanguage = BibleLanguage.ENGLISH,
    val fontSizeSp: Float = 18f,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val lastBookNumber: Int = 43,
    val lastChapter: Int = 3,
    val githubOwner: String = "",
    val customApkUrl: String = ""
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_BOOK = intPreferencesKey("last_book")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val GITHUB_OWNER = stringPreferencesKey("github_owner")
        val CUSTOM_APK_URL = stringPreferencesKey("custom_apk_url")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            language = BibleLanguage.fromCode(prefs[Keys.LANGUAGE] ?: BibleLanguage.ENGLISH.code),
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 18f).coerceIn(14f, 28f),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.code),
            lastBookNumber = (prefs[Keys.LAST_BOOK] ?: 43).coerceIn(1, 66),
            lastChapter = (prefs[Keys.LAST_CHAPTER] ?: 3).coerceAtLeast(1),
            githubOwner = prefs[Keys.GITHUB_OWNER].orEmpty(),
            customApkUrl = prefs[Keys.CUSTOM_APK_URL].orEmpty()
        )
    }

    suspend fun setLanguage(language: BibleLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(14f, 28f) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setLastRead(bookNumber: Int, chapter: Int) {
        context.dataStore.edit {
            it[Keys.LAST_BOOK] = bookNumber.coerceIn(1, 66)
            it[Keys.LAST_CHAPTER] = chapter.coerceAtLeast(1)
        }
    }

    suspend fun setGithubOwner(owner: String) {
        context.dataStore.edit {
            it[Keys.GITHUB_OWNER] = owner.trim().removePrefix("@")
        }
    }

    suspend fun setCustomApkUrl(url: String) {
        context.dataStore.edit {
            it[Keys.CUSTOM_APK_URL] = url.trim()
        }
    }
}
