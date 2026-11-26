package it.ioon.bancamovilboro.support.data

import it.ioon.bancamovilboro.support.model.SupportContactType

expect fun openSupportContact(type: SupportContactType, contactValue: String): Boolean

fun openSupportContactOption(type: SupportContactType, contactValue: String): Boolean =
    openSupportContact(type, contactValue)
