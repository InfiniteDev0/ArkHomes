package com.arkhomes.core.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arkhomes.core.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by
        preferencesDataStore(name = Constants.PREFS_DATASTORE_NAME)

@Singleton
class AppPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    private val dataStore = context.dataStore

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey(Constants.KEY_ONBOARDING_COMPLETED)
        val AUTH_TOKEN = stringPreferencesKey(Constants.KEY_AUTH_TOKEN)
        val USER_ID = stringPreferencesKey(Constants.KEY_USER_ID)
        val USER_ROLE = stringPreferencesKey(Constants.KEY_USER_ROLE)
    }

    val isOnboardingCompleted: Flow<Boolean> =
            dataStore.data.map { prefs -> prefs[Keys.ONBOARDING_COMPLETED] ?: false }

    val authToken: Flow<String?> = dataStore.data.map { prefs -> prefs[Keys.AUTH_TOKEN] }

    val userId: Flow<String?> = dataStore.data.map { prefs -> prefs[Keys.USER_ID] }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun saveAuthToken(token: String) {
        dataStore.edit { prefs -> prefs[Keys.AUTH_TOKEN] = token }
    }

    suspend fun saveUserId(userId: String) {
        dataStore.edit { prefs -> prefs[Keys.USER_ID] = userId }
    }

    suspend fun saveUserRole(role: String) {
        dataStore.edit { prefs -> prefs[Keys.USER_ROLE] = role }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.AUTH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_ROLE)
        }
    }
}
