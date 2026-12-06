package com.bookxpert.profilemanagement.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual fun formatDate(epochMillis: Long): String {
    if (epochMillis <= 0) return ""
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return formatter.format(Date(epochMillis))
}
