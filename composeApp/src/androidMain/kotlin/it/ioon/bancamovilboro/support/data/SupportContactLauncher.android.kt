package it.ioon.bancamovilboro.support.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import it.ioon.bancamovilboro.support.model.SupportContactType

private var appContext: Context? = null

fun SupportContactLauncherAndroidInit(context: Context) {
    appContext = context.applicationContext
}

actual fun openSupportContact(type: SupportContactType, contactValue: String): Boolean {
    val context = appContext ?: return false
    val intent =
        when (type) {
            SupportContactType.WHATSAPP -> buildWhatsAppIntent(context, contactValue)
            SupportContactType.PHONE -> buildPhoneIntent(contactValue)
            SupportContactType.EMAIL -> buildEmailIntent(contactValue)
        }?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false

    return launchIntent(context, intent)
}

private fun launchIntent(context: Context, intent: Intent): Boolean =
    runCatching {
        if (intent.resolveActivity(context.packageManager) == null) return false
        context.startActivity(intent)
        true
    }.getOrDefault(false)

private fun buildPhoneIntent(contactValue: String): Intent {
    val phone = contactValue.filter { it.isDigit() || it == '+' }
    return Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
}

private fun buildEmailIntent(contactValue: String): Intent {
    val email = contactValue.trim()
    return Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:$email")
    }
}

private fun buildWhatsAppIntent(context: Context, contactValue: String): Intent? {
    val digits = contactValue.filter { it.isDigit() }
    val uri = Uri.parse("https://wa.me/$digits")
    val whatsappIntent =
        Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(WHATSAPP_PACKAGE)
        }
    if (whatsappIntent.resolveActivity(context.packageManager) != null) {
        return whatsappIntent
    }
    return Intent(Intent.ACTION_VIEW, uri)
}

private const val WHATSAPP_PACKAGE = "com.whatsapp"
