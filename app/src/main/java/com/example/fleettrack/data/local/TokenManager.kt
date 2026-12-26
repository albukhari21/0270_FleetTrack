package com.example.fleettrack.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.fleetTrackDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fleettrack_session_prefs"
)

data class UserSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val role: String? = null,
    val userName: String? = null,
    val userEmail: String? = null
) {
    val isLoggedIn: Boolean
        get() = !accessToken.isNullOrBlank() && !refreshToken.isNullOrBlank()
}

/**
 * Pengelola sesi pengguna & token JWT menggunakan Preferences DataStore (tanpa Room).
 */
class TokenManager(context: Context) {

    private val dataStore = context.applicationContext.fleetTrackDataStore

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_ROLE = stringPreferencesKey("role")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }

    val sessionFlow: Flow<UserSession> = dataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN],
            refreshToken = prefs[KEY_REFRESH_TOKEN],
            role = prefs[KEY_ROLE],
            userName = prefs[KEY_USER_NAME],
            userEmail = prefs[KEY_USER_EMAIL]
        )
    }

    val accessTokenFlow: Flow<String?> = dataStore.data.map { it[KEY_ACCESS_TOKEN] }
    val refreshTokenFlow: Flow<String?> = dataStore.data.map { it[KEY_REFRESH_TOKEN] }
    val roleFlow: Flow<String?> = dataStore.data.map { it[KEY_ROLE] }
    val userNameFlow: Flow<String?> = dataStore.data.map { it[KEY_USER_NAME] }
    val userEmailFlow: Flow<String?> = dataStore.data.map { it[KEY_USER_EMAIL] }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: String,
        userName: String,
        userEmail: String
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_ROLE] = role
            prefs[KEY_USER_NAME] = userName
            prefs[KEY_USER_EMAIL] = userEmail
        }
    }

    suspend fun updateAccessToken(newAccessToken: String) {
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = newAccessToken
        }
    }

    suspend fun getAccessToken(): String? = accessTokenFlow.first()

    suspend fun getRefreshToken(): String? = refreshTokenFlow.first()

    suspend fun getRole(): String? = roleFlow.first()

    suspend fun getUserName(): String? = userNameFlow.first()

    suspend fun getUserEmail(): String? = userEmailFlow.first()

    suspend fun getSession(): UserSession = sessionFlow.first()

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_ROLE)
            prefs.remove(KEY_USER_NAME)
            prefs.remove(KEY_USER_EMAIL)
        }
    }
}
