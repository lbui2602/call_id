package com.callerid.call.blocker.security.helpers

import android.annotation.SuppressLint
import android.icu.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@SuppressLint("SimpleDateFormat")
fun Calendar.toString(format: String): String {
    val simpleDateFormat = SimpleDateFormat(format, Locale.getDefault())
    return simpleDateFormat.format(this.time)
}

fun Long?.toDateString(format: String): String {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = this ?: calendar.timeInMillis
    val simpleDateFormat = SimpleDateFormat(format, Locale.getDefault())
    return simpleDateFormat.format(calendar.time)
}


