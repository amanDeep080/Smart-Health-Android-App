package com.example.smarthealthtracker.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "health_prefs")

class PreferencesHelper(private val context: Context) {

    companion object {
        val IS_LOGGED_IN        = booleanPreferencesKey("is_logged_in")
        val USER_EMAIL          = stringPreferencesKey("user_email")
        val USER_NAME           = stringPreferencesKey("user_name")
        val USER_ROLE           = stringPreferencesKey("user_role") // "patient" or "doctor"
        val REMEMBER_ME         = booleanPreferencesKey("remember_me")
        val DARK_MODE           = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_ON    = booleanPreferencesKey("notifications_on")
        val LAST_LOGGED_EMAIL   = stringPreferencesKey("last_logged_email")
        val LAST_LOGGED_PASS    = stringPreferencesKey("last_logged_pass")
        val APP_LANGUAGE        = stringPreferencesKey("app_language")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[IS_LOGGED_IN] ?: false }

    val userRole: Flow<String?> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[USER_ROLE] }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[DARK_MODE] ?: false }

    val notificationsOn: Flow<Boolean> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[NOTIFICATIONS_ON] ?: true }

    val userEmail: Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[USER_EMAIL] ?: "" }

    val userName: Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[USER_NAME] ?: "" }

    val lastEmail: Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[LAST_LOGGED_EMAIL] ?: "" }

    val lastPass: Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[LAST_LOGGED_PASS] ?: "" }

    val language: Flow<String> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[APP_LANGUAGE] ?: "en" }

    suspend fun setLoggedIn(value: Boolean, email: String = "", name: String = "", role: String = "") {
        context.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = value
            if (email.isNotEmpty()) prefs[USER_EMAIL] = email
            if (name.isNotEmpty())  prefs[USER_NAME]  = name
            if (role.isNotEmpty())  prefs[USER_ROLE]  = role
        }
    }

    suspend fun setUserRole(role: String) {
        context.dataStore.edit { it[USER_ROLE] = role }
    }

    suspend fun setRememberMe(email: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[REMEMBER_ME]       = true
            prefs[LAST_LOGGED_EMAIL] = email
            prefs[LAST_LOGGED_PASS]  = password
        }
    }

    suspend fun clearRememberMe() {
        context.dataStore.edit { prefs ->
            prefs[REMEMBER_ME]       = false
            prefs[LAST_LOGGED_EMAIL] = ""
            prefs[LAST_LOGGED_PASS]  = ""
        }
    }

    suspend fun setDarkMode(value: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = value }
    }

    suspend fun setNotifications(value: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ON] = value }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[APP_LANGUAGE] = lang }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = false
            prefs[USER_EMAIL]   = ""
            prefs[USER_NAME]    = ""
            // We usually keep USER_ROLE for the next session's splash logic
        }
    }
}
