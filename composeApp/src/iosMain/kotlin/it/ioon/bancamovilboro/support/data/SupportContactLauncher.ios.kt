@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package it.ioon.bancamovilboro.support.data

import it.ioon.bancamovilboro.support.model.SupportContactType
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual fun openSupportContact(type: SupportContactType, contactValue: String): Boolean {
    val application = UIApplication.sharedApplication

    return when (type) {
        SupportContactType.WHATSAPP -> {
            val digits = contactValue.filter { it.isDigit() }
            val deepLink = "whatsapp://send?phone=$digits"
            val webLink = "https://wa.me/$digits"
            openExternalUrl(application, deepLink, requireCanOpen = true) ||
                openExternalUrl(application, webLink, requireCanOpen = false)
        }
        SupportContactType.PHONE -> {
            val phone = contactValue.filter { it.isDigit() || it == '+' }
            openExternalUrl(application, "tel:$phone", requireCanOpen = true) ||
                openExternalUrl(application, "tel:$phone", requireCanOpen = false)
        }
        SupportContactType.EMAIL -> {
            val email = contactValue.trim()
            val mailto = "mailto:$email"
            openExternalUrl(application, mailto, requireCanOpen = true) ||
                openExternalUrl(application, mailto, requireCanOpen = false)
        }
    }
}

private fun openExternalUrl(
    application: UIApplication,
    urlString: String,
    requireCanOpen: Boolean,
): Boolean {
    val url = NSURL.URLWithString(urlString) ?: return false
    if (requireCanOpen && !application.canOpenURL(url)) return false

    application.openURL(
        url,
        options = emptyMap<Any?, Any?>(),
        completionHandler = null,
    )
    return true
}
