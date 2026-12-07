package com.bookxpert.profilemanagement.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

actual fun formatDate(epochMillis: Long): String {
    if (epochMillis <= 0) return ""
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(epochMillis))
}
