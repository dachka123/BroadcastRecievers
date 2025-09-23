package com.example.broadcastrecievers

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.broadcastrecievers.utils.DataUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventReceiver: BroadcastReceiver() {
    // Create a coroutine scope for handling events
    private val receiverScope = CoroutineScope(Dispatchers.IO)

//    @Suppress("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("EventReceiver", "Received intent: ${intent.action}")

        val dataStoreManager = DataStoreManager(context)
        val notificationManager = EventNotificationManager(context)
       val timestamp = DataUtils.formatTime()

        receiverScope.launch {
            try {
                when (intent.action) {
                    Intent.ACTION_BOOT_COMPLETED -> {
                        val event = EventData(
                            message = "Device booted",
                            timestamp = timestamp,
                            priority = 1,
                            source = "System",
                            type = EventType.BOOT
                        )
                        dataStoreManager.saveEvent(event)
                        checkPermission(
                            context,
                            notificationManager,
                            event
                        )

                    }

                    Intent.ACTION_POWER_CONNECTED -> {
                        val event = EventData(
                            message = "Power connected",
                            timestamp = timestamp,
                            priority = 2,
                            source = "System",
                            type = EventType.POWER
                        )
                        dataStoreManager.saveEvent(event)
                        checkPermission(
                            context,
                            notificationManager,
                            event
                        )
                    }

                    Intent.ACTION_POWER_DISCONNECTED -> {
                        val event = EventData(
                            message = "Power disconnected",
                            timestamp = timestamp,
                            priority = 2,
                            source = "System",
                            type = EventType.POWER
                        )
                        dataStoreManager.saveEvent(event)
                        checkPermission(
                            context,
                            notificationManager,
                            event
                        )
                    }

                    Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                        val isOn = intent.getBooleanExtra("state", false)
                        val event = EventData(
                            message = "Airplane mode ${if (isOn) "ON" else "OFF"}",
                            timestamp = timestamp,
                            priority = 1,
                            source = "System",
                            type = EventType.AIRPLANE
                        )
                        dataStoreManager.saveEvent(event)
                        checkPermission(
                            context,
                            notificationManager,
                            event
                        )
                    }

                    else -> Log.d("EventReceiver", "Unhandled action: ${intent.action}")
                }
            } catch (e: Exception) {
                Log.e("EventReceiver", "Error processing event: ${intent.action}", e)
            }
        }
    }
}

private fun checkPermission(
    context: Context,
    notificationManager: EventNotificationManager,
    eventData: EventData
){
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED -> {
                when(eventData.type){
                    EventType.POWER -> notificationManager.showPowerNotification(true, eventData.timestamp)
                    EventType.AIRPLANE -> notificationManager.showAirplaneModeNotification(true, eventData.timestamp)
                    EventType.BOOT -> notificationManager.showBootNotification(eventData.timestamp)
                }
            }

        }
    }
}

enum class EventType(){
    POWER,
    BOOT,
    AIRPLANE
}