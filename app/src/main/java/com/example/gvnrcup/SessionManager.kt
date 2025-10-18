package com.example.gvnrcup

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.example.gvnrcup.dataStore   // 👈 add this import

class SessionManager(private val context: Context) {

    companion object {
        private val USER_ROLE = stringPreferencesKey("user_role")
        private val USERNAME = stringPreferencesKey("username")
    }

    suspend fun saveUserSession(username: String, role: String) {
        context.dataStore.edit { prefs ->
            prefs[USERNAME] = username
            prefs[USER_ROLE] = role
        }
    }

    val userRole: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USER_ROLE] ?: "guest"
    }

    val username: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[USERNAME] ?: ""
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
