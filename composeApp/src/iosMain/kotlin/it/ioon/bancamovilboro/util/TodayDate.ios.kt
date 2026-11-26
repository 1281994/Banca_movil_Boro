package it.ioon.bancamovilboro.util

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter

actual fun todayIsoDate(): String {
    val formatter = NSDateFormatter()
    formatter.dateFormat = "yyyy-MM-dd"
    return formatter.stringFromDate(NSDate())
}
