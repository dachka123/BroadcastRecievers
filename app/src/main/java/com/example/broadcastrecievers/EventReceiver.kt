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

        // Create a PendingResult to signal the receiver's completion
        val pendingResult = goAsync()

        receiverScope.launch {
            try {
                when (intent.action) {
                    Intent.ACTION_BOOT_COMPLETED -> {
                        Log.d("EventReceiver", "Boot completed at: $timestamp")
                        dataStoreManager.saveEvent("BOOT", timestamp)
                        notificationManager.showBootNotification(timestamp)
                    }
                    Intent.ACTION_POWER_CONNECTED -> {
                        Log.d("EventReceiver", "Power connected at: $timestamp")
                        dataStoreManager.saveEvent("POWER", "Connected - $timestamp")
                        notificationManager.showPowerNotification(true, timestamp)
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        Log.d("EventReceiver", "Power disconnected at: $timestamp")
                        dataStoreManager.saveEvent("POWER", "Disconnected - $timestamp")
                        notificationManager.showPowerNotification(false, timestamp)

                    }
                    Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                        val isAirplaneModeOn = intent.getBooleanExtra("state", false)
                        val status = if (isAirplaneModeOn) "ON" else "OFF"
                        Log.d("EventReceiver", "Airplane mode $status at: $timestamp")
                        dataStoreManager.saveEvent("AIRPLANE", "$timestamp - $status")
                        notificationManager.showAirplaneModeNotification(isAirplaneModeOn, timestamp)
                    }
                    else -> {
                        Log.d("EventReceiver", "Unhandled action: ${intent.action}")
                    }
                }
            } catch (e: Exception) {
                Log.e("EventReceiver", "Error saving event for action: ${intent.action}", e)
            } finally {
                // Signal the receiver's completion
                pendingResult.finish()
            }
        }
    }
}