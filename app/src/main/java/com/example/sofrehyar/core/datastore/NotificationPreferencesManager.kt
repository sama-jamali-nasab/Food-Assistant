package com.example.sofrehyar.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notifDataStore: DataStore<Preferences> by preferencesDataStore(name = "notification_prefs")

class NotificationPreferencesManager(private val context: Context) {

    companion object {
        val KEY_EXPIRY_NOTIF: Preferences.Key<Boolean> = booleanPreferencesKey("expiry_notif")
        val KEY_DAYS_BEFORE: Preferences.Key<Int> = intPreferencesKey("days_before_expiry")
        val KEY_NOTIF_TIME: Preferences.Key<String> = stringPreferencesKey("notif_time")
        val KEY_DAILY_RECIPE_NOTIF: Preferences.Key<Boolean> = booleanPreferencesKey("daily_recipe_notif")
        val KEY_SHOPPING_NOTIF: Preferences.Key<Boolean> = booleanPreferencesKey("shopping_notif")
    }

    val expiryNotifFlow: Flow<Boolean> = context.notifDataStore.data.map { preferences ->
        preferences[KEY_EXPIRY_NOTIF] ?: true
    }

    val daysBeforeFlow: Flow<Int> = context.notifDataStore.data.map { preferences ->
        preferences[KEY_DAYS_BEFORE] ?: 2
    }

    val notifTimeFlow: Flow<String> = context.notifDataStore.data.map { preferences ->
        preferences[KEY_NOTIF_TIME] ?: "09:00"
    }

    val dailyRecipeNotifFlow: Flow<Boolean> = context.notifDataStore.data.map { preferences ->
        preferences[KEY_DAILY_RECIPE_NOTIF] ?: true
    }

    val shoppingNotifFlow: Flow<Boolean> = context.notifDataStore.data.map { preferences ->
        preferences[KEY_SHOPPING_NOTIF] ?: false
    }

    suspend fun saveExpiryNotif(enabled: Boolean) {
        context.notifDataStore.edit { preferences ->
            preferences[KEY_EXPIRY_NOTIF] = enabled
        }
    }

    suspend fun saveDaysBefore(days: Int) {
        context.notifDataStore.edit { preferences ->
            preferences[KEY_DAYS_BEFORE] = days
        }
    }

    suspend fun saveNotifTime(time: String) {
        context.notifDataStore.edit { preferences ->
            preferences[KEY_NOTIF_TIME] = time
        }
    }

    suspend fun saveDailyRecipeNotif(enabled: Boolean) {
        context.notifDataStore.edit { preferences ->
            preferences[KEY_DAILY_RECIPE_NOTIF] = enabled
        }
    }

    suspend fun saveShoppingNotif(enabled: Boolean) {
        context.notifDataStore.edit { preferences ->
            preferences[KEY_SHOPPING_NOTIF] = enabled
        }
    }
}
