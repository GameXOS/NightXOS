package com.example.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.launcher.model.PersistedLauncherState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "nightxos_launcher_prefs")

class LauncherPreferencesStore(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stateAdapter = moshi.adapter(PersistedLauncherState::class.java)
    private val keyState = stringPreferencesKey("launcher_state_json_v1")

    val stateFlow: Flow<PersistedLauncherState?> = context.launcherDataStore.data
        .catch { /* emit null on read error */ }
        .map { prefs ->
            val raw = prefs[keyState] ?: return@map null
            try {
                stateAdapter.fromJson(raw)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun saveState(state: PersistedLauncherState) {
        try {
            val json = stateAdapter.toJson(state)
            context.launcherDataStore.edit { prefs ->
                prefs[keyState] = json
            }
        } catch (_: Exception) {
            // Silently ignore serialization anomalies
        }
    }
}
