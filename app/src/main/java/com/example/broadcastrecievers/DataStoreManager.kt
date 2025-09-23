package com.example.broadcastrecievers

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore("event_timestamps")

@Serializable
data class EventData(
    val message: String,
    val timestamp: String,
    val priority: Int = 0,
    val source: String = "System",
    val type: EventType = EventType.POWER
){
    val title = "$message - $timestamp"
}

class DataStoreManager(private val context: Context) {
    companion object {
        private val BOOT_EVENTS_KEY = stringPreferencesKey("boot_events")
        private val AIRPLANE_EVENTS_KEY = stringPreferencesKey("airplane_events")
        private val POWER_EVENTS_KEY = stringPreferencesKey("power_events")
        private const val MAX_EVENTS_PER_TYPE = 50
    }

    //Uses kotlinx.serialization to convert List<EventData> to a JSON string for storage.
    //decode() safely tries to parse JSON → returns empty list if parsing fails.
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()

    private fun List<EventData>.encode() = json.encodeToString(this)
    private fun String.decode() = runCatching { json.decodeFromString<List<EventData>>(this) }.getOrElse { emptyList() }

    private fun getKeyForType(type: EventType) = when (type) {
        EventType.BOOT ->  BOOT_EVENTS_KEY
        EventType.AIRPLANE  -> AIRPLANE_EVENTS_KEY
        EventType.POWER  -> POWER_EVENTS_KEY
    }

    suspend fun saveEvent(event: EventData) {
        mutex.withLock {
            context.dataStore.edit { prefs ->
                val key = getKeyForType(event.type)
                val current = prefs[key]?.decode()?.toMutableList() ?: mutableListOf()
                current.add(event)
                if (current.size > MAX_EVENTS_PER_TYPE) current.removeAt(0)
                prefs[key] = current.encode()
            }
        }
    }

    //Exposes Flow<List<EventData>>, so UI can observe events in real-time.
    //If reading fails (e.g., corrupted data), emits empty list instead of crashing.
    //UI can use collect() or collectAsState() (in Compose) to display live data.
    val bootEventsFlow: Flow<List<EventData>> = context.dataStore.data
        .catch { e ->
            Log.e("DataStoreManager", "Error reading boot events", e)
            emit(emptyPreferences())
        }
        .map { it[BOOT_EVENTS_KEY]?.decode() ?: emptyList() }

    val airplaneEventsFlow: Flow<List<EventData>> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[AIRPLANE_EVENTS_KEY]?.decode() ?: emptyList() }

    val powerEventsFlow: Flow<List<EventData>> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[POWER_EVENTS_KEY]?.decode() ?: emptyList() }
}