package com.example.broadcastrecievers.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DataUtils {

    fun formatTime(): String{
        val dateFormat = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }
}