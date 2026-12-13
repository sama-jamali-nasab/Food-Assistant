package com.example.sofrehyar.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class TokenManager(private val context: Context) {

    companion object {
        val TOKEN_KEY: Preferences.Key<String> = stringPreferencesKey("jwt_token")
    }

    // خواندن توکن به صورت Flow
    val tokenFlow: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }

    // ذخیره توکن در MutablePreferences
    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    // حذف توکن هنگام خروج
    suspend fun clearToken() {
        context.dataStore.edit { preferences: MutablePreferences ->
            preferences.remove(TOKEN_KEY)
        }
    }
}
