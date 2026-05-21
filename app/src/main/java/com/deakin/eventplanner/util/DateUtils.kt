package com.deakin.eventplanner.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {

    private val displayFormat = SimpleDateFormat("EEE, dd MMM yyyy  h:mm a", Locale.getDefault())
    private val shortFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    fun formatFull(millis: Long): String = displayFormat.format(Date(millis))

    fun formatDate(millis: Long): String = shortFormat.format(Date(millis))

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))
}
