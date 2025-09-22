package com.example.broadcastrecievers

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.broadcastrecievers.ui.theme.BroadcastRecieversTheme

class MainActivity : ComponentActivity() {
    private lateinit var dataStoreManager: DataStoreManager
    private lateinit var eventReceiver: EventReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dataStoreManager = DataStoreManager(applicationContext)
        eventReceiver = EventReceiver()

        try {
            val dynamicFilter = IntentFilter().apply {
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            }
            registerReceiver(eventReceiver, dynamicFilter)
            Log.d("MainActivity", "Broadcast receiver registered successfully")
        } catch (e: Exception) {
            Log.e("MainActivity", "Failed to register broadcast receiver", e)
        }

        enableEdgeToEdge()
        setContent {
            BroadcastRecieversTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EventScreen(
                        dataStoreManager = dataStoreManager,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(eventReceiver)
        } catch (e: IllegalArgumentException) {
            Log.e("MainActivity", "Receiver was not registered")
        }
    }
}


