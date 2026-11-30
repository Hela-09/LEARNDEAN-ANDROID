package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppFontChoice
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "learndean_prefs")

data class LocalAppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val fontChoice: AppFontChoice = AppFontChoice.ROBOTO,
    val selectedVoiceName: String = "",
    val notificationsEnabled: Boolean = true,
    val dailyGoalMinutes: Int = 40
)

class UserPreferencesRepository(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val VOICE_NAME = stringPreferencesKey("selected_voice_name")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = appContext.dataStore.data.map { prefs ->
        LocalAppPreferences(
            themeMode = AppThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            fontChoice = AppFontChoice.fromRaw(prefs[Keys.FONT_CHOICE]),
            selectedVoiceName = prefs[Keys.VOICE_NAME].orEmpty(),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 40).coerceIn(10, 240)
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        appContext.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFontChoice(choice: AppFontChoice) {
        appContext.dataStore.edit { it[Keys.FONT_CHOICE] = choice.name }
    }

    suspend fun setSelectedVoiceName(voiceName: String) {
        appContext.dataStore.edit { it[Keys.VOICE_NAME] = voiceName }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        appContext.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(10, 240) }
    }
}
