package com.example.broadcastrecievers

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("event_timestamps")

class DataStoreManager(private val context: Context) {
    companion object {
        private val BOOT_EVENTS_KEY = stringPreferencesKey("boot_events")
        private val AIRPLANE_EVENTS_KEY = stringPreferencesKey("airplane_events")
        private val POWER_EVENTS_KEY = stringPreferencesKey("power_events")

        private const val EVENT_SEPARATOR = "|"
        private const val MAX_EVENTS_PER_TYPE = 50 // Limit to prevent excessive storage
    }

    //context.dataStore.data-> reads all key-value pairs from DataStore
    //it[BOOT_EVENTS_KEY] → gets the stored string for boot events
    val bootEventsFlow: Flow<List<String>> = context.dataStore.data.map {
        it[BOOT_EVENTS_KEY]?.split(EVENT_SEPARATOR)?.filter { event -> event.isNotEmpty() } ?: emptyList()
    }

    val airplaneEventsFlow: Flow<List<String>> = context.dataStore.data.map {
        it[AIRPLANE_EVENTS_KEY]?.split(EVENT_SEPARATOR)?.filter { event -> event.isNotEmpty() } ?: emptyList()
    }

    val powerEventsFlow: Flow<List<String>> = context.dataStore.data.map {
        it[POWER_EVENTS_KEY]?.split(EVENT_SEPARATOR)?.filter { event -> event.isNotEmpty() } ?: emptyList()
    }

    suspend fun saveEvent(eventType: String, timestamp: String) {
        context.dataStore.edit { prefs ->
            val key = when (eventType) {
                "BOOT" -> BOOT_EVENTS_KEY
                "AIRPLANE" -> AIRPLANE_EVENTS_KEY
                "POWER" -> POWER_EVENTS_KEY
                else -> return@edit
            }

            val existingEvents = prefs[key]?.split(EVENT_SEPARATOR)?.filter { it.isNotEmpty() }?.toMutableList() ?: mutableListOf()
            existingEvents.add(timestamp)

            if (existingEvents.size > MAX_EVENTS_PER_TYPE) {
                existingEvents.removeAt(0)
            }

            prefs[key] = existingEvents.joinToString(EVENT_SEPARATOR)
        }
    }
}