package com.bookxpert.profilemanagement.util

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.dateWithTimeIntervalSince1970

actual fun formatDate(epochMillis: Long): String {
    if (epochMillis <= 0) return ""
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    val formatter = NSDateFormatter()
    formatter.dateFormat = "dd MMM yyyy"
    return formatter.stringFromDate(date)
}
