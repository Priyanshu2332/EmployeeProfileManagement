package com.bookxpert.profilemanagement.util

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSTimeZone
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.Foundation.timeZoneWithName

actual fun formatDate(epochMillis: Long): String {
    if (epochMillis <= 0) return ""
    val date = NSDate.dateWithTimeIntervalSince1970(epochMillis / 1000.0)
    val formatter = NSDateFormatter()
    formatter.timeZone = NSTimeZone.timeZoneWithName("UTC")!!
    formatter.dateFormat = "dd MMM yyyy"
    return formatter.stringFromDate(date)
}
