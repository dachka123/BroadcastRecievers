package com.example.broadcastrecievers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventScreen(
    dataStoreManager: DataStoreManager,
    modifier: Modifier
) {
    val bootEvents by dataStoreManager.bootEventsFlow.collectAsState(initial = emptyList())
    val airplaneEvents by dataStoreManager.airplaneEventsFlow.collectAsState(initial = emptyList())
    val powerEvents by dataStoreManager.powerEventsFlow.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            EventSection(
                title = "Boot Completed Events",
                events = bootEvents,
                emptyMessage = "No boot events recorded"
            )
        }

        item {
            EventSection(
                title = "Airplane Mode Events",
                events = airplaneEvents,
                emptyMessage = "No airplane mode events recorded"
            )
        }

        item {
            EventSection(
                title = "Power Connected Events",
                events = powerEvents,
                emptyMessage = "No power connection events recorded"
            )
        }
    }
}