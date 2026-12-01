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
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "learndean_prefs")

object AppPinCrypto {
    private val secureRandom = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin:LearnDeanPin".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return hashed.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, salt: String, expectedHash: String): Boolean {
        if (pin.isBlank() || salt.isBlank() || expectedHash.isBlank()) return false
        val actual = hashPin(pin, salt)
        return MessageDigest.isEqual(actual.toByteArray(Charsets.UTF_8), expectedHash.toByteArray(Charsets.UTF_8))
    }
}

data class LocalAppPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val fontChoice: AppFontChoice = AppFontChoice.ROBOTO,
    val selectedVoiceName: String = "",
    val notificationsEnabled: Boolean = true,
    val dailyGoalMinutes: Int = 40,
    val appPinHash: String = "",
    val appPinSalt: String = "",
    val biometricLockEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val notifyResults: Boolean = true,
    val notifyLessons: Boolean = true,
    val notifySecurity: Boolean = true
) {
    val hasAppPin: Boolean
        get() = appPinHash.isNotBlank() && appPinSalt.isNotBlank()
}

class UserPreferencesRepository(context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val VOICE_NAME = stringPreferencesKey("selected_voice_name")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val APP_PIN_HASH = stringPreferencesKey("app_pin_hash")
        val APP_PIN_SALT = stringPreferencesKey("app_pin_salt")
        val BIOMETRIC_LOCK_ENABLED = booleanPreferencesKey("biometric_lock_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val NOTIFY_RESULTS = booleanPreferencesKey("notify_results")
        val NOTIFY_LESSONS = booleanPreferencesKey("notify_lessons")
        val NOTIFY_SECURITY = booleanPreferencesKey("notify_security")
    }

    val preferencesFlow: Flow<LocalAppPreferences> = appContext.dataStore.data.map { prefs ->
        LocalAppPreferences(
            themeMode = AppThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            fontChoice = AppFontChoice.fromRaw(prefs[Keys.FONT_CHOICE]),
            selectedVoiceName = prefs[Keys.VOICE_NAME].orEmpty(),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dailyGoalMinutes = (prefs[Keys.DAILY_GOAL_MINUTES] ?: 40).coerceIn(10, 240),
            appPinHash = prefs[Keys.APP_PIN_HASH].orEmpty(),
            appPinSalt = prefs[Keys.APP_PIN_SALT].orEmpty(),
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK_ENABLED] ?: false,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 18).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
            notifyResults = prefs[Keys.NOTIFY_RESULTS] ?: true,
            notifyLessons = prefs[Keys.NOTIFY_LESSONS] ?: true,
            notifySecurity = prefs[Keys.NOTIFY_SECURITY] ?: true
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

    suspend fun setAppPin(pin: String) {
        val salt = AppPinCrypto.generateSalt()
        val hash = AppPinCrypto.hashPin(pin, salt)
        appContext.dataStore.edit {
            it[Keys.APP_PIN_SALT] = salt
            it[Keys.APP_PIN_HASH] = hash
        }
    }

    suspend fun clearAppPin() {
        appContext.dataStore.edit {
            it[Keys.APP_PIN_SALT] = ""
            it[Keys.APP_PIN_HASH] = ""
            it[Keys.BIOMETRIC_LOCK_ENABLED] = false
        }
    }

    suspend fun setBiometricLockEnabled(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.BIOMETRIC_LOCK_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        appContext.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setNotificationChannelPrefs(
        results: Boolean? = null,
        lessons: Boolean? = null,
        security: Boolean? = null
    ) {
        appContext.dataStore.edit { prefs ->
            results?.let { prefs[Keys.NOTIFY_RESULTS] = it }
            lessons?.let { prefs[Keys.NOTIFY_LESSONS] = it }
            security?.let { prefs[Keys.NOTIFY_SECURITY] = it }
        }
    }
}
