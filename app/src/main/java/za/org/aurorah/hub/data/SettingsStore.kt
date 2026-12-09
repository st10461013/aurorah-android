package za.org.aurorah.hub.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Persists the user's in-app settings (dark mode, notifications, low-data mode) on the device. */
class SettingsStore(private val context: Context) {
    private val darkKey = booleanPreferencesKey("dark_mode")
    private val notifKey = booleanPreferencesKey("notifications")
    private val lowDataKey = booleanPreferencesKey("low_data")

    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[darkKey] ?: false }
    val notifications: Flow<Boolean> = context.dataStore.data.map { it[notifKey] ?: true }
    val lowData: Flow<Boolean> = context.dataStore.data.map { it[lowDataKey] ?: false }

    suspend fun setDarkMode(v: Boolean) = context.dataStore.edit { it[darkKey] = v }
    suspend fun setNotifications(v: Boolean) = context.dataStore.edit { it[notifKey] = v }
    suspend fun setLowData(v: Boolean) = context.dataStore.edit { it[lowDataKey] = v }
}
