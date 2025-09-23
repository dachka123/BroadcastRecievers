package com.example.broadcastrecievers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventReceiver: BroadcastReceiver() {
    // Create a coroutine scope for handling events
    private val receiverScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Suppress("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("EventReceiver", "Received intent: ${intent.action}")

        val dataStoreManager = DataStoreManager(context)
        val notificationManager = EventNotificationManager(context)
        val dateFormat = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault())
        val timestamp = dateFormat.format(Date())

        val pendingResult = goAsync()

        receiverScope.launch {
            try {
                when (intent.action) {
                    Intent.ACTION_BOOT_COMPLETED -> {
                        val event = EventData(
                            message = "Device booted",
                            timestamp = timestamp,
                            priority = 1,
                            source = "System"
                        )
                        dataStoreManager.saveEvent("BOOT", event)
                        notificationManager.showBootNotification(timestamp)
                    }

                    Intent.ACTION_POWER_CONNECTED -> {
                        val event = EventData(
                            message = "Power connected",
                            timestamp = timestamp,
                            priority = 2,
                            source = "System"
                        )
                        dataStoreManager.saveEvent("POWER", event)
                        notificationManager.showPowerNotification(true, timestamp)
                    }

                    Intent.ACTION_POWER_DISCONNECTED -> {
                        val event = EventData(
                            message = "Power disconnected",
                            timestamp = timestamp,
                            priority = 2,
                            source = "System"
                        )
                        dataStoreManager.saveEvent("POWER", event)
                        notificationManager.showPowerNotification(false, timestamp)
                    }

                    Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                        val isOn = intent.getBooleanExtra("state", false)
                        val event = EventData(
                            message = "Airplane mode ${if (isOn) "ON" else "OFF"}",
                            timestamp = timestamp,
                            priority = 1,
                            source = "System"
                        )
                        dataStoreManager.saveEvent("AIRPLANE", event)
                        notificationManager.showAirplaneModeNotification(isOn, timestamp)
                    }

                    else -> Log.d("EventReceiver", "Unhandled action: ${intent.action}")
                }
            } catch (e: Exception) {
                Log.e("EventReceiver", "Error processing event: ${intent.action}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}