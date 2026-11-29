package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nutricloud_session")

data class SessionState(
    val userId: Long? = null,
    val role: String? = null
)

class SessionPreferences(private val context: Context) {
    private val keyUserId = longPreferencesKey("logged_in_user_id")
    private val keyRole = stringPreferencesKey("logged_in_role")

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        val uid = prefs[keyUserId]
        val role = prefs[keyRole]
        SessionState(userId = uid, role = role)
    }

    suspend fun saveSession(userId: Long, role: String) {
        context.dataStore.edit { prefs ->
            prefs[keyUserId] = userId
            prefs[keyRole] = role
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(keyUserId)
            prefs.remove(keyRole)
        }
    }
}
