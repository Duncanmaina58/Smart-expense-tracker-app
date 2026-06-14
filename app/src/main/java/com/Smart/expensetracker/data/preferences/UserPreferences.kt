package com.Smart.expensetracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    val userId: Flow<Int> = context.dataStore.data.map { it[USER_ID] ?: -1 }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "" }
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }

    suspend fun saveUser(id: Int, name: String) {
        context.dataStore.edit {
            it[USER_ID] = id
            it[USER_NAME] = name
            it[IS_LOGGED_IN] = true
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.clear() }
    }
}