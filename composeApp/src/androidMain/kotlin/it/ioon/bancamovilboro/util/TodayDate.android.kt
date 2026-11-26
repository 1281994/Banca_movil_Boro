package it.ioon.bancamovilboro.util

import java.time.LocalDate

actual fun todayIsoDate(): String = LocalDate.now().toString()
