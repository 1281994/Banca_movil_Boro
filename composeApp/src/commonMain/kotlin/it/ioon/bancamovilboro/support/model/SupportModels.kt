package it.ioon.bancamovilboro.support.model

import org.jetbrains.compose.resources.DrawableResource

enum class SupportContactType {
    WHATSAPP,
    PHONE,
    EMAIL,
}

data class ContactOption(
    val title: String,
    val subtitle: String,
    val buttonText: String,
    val icon: DrawableResource,
    val type: SupportContactType,
    val contactValue: String,
)

data class FAQCategory(
    val id: String,
    val title: String,
    val questionCount: Int,
    val icon: DrawableResource,
)

data class SupportFaqItem(
    val id: String,
    val number: Int,
    val question: String,
    val answer: String,
)

data class SupportSchedule(
    val weekdayRange: String,
    val weekdayHours: String,
    val saturdayRange: String,
    val saturdayHours: String,
    val sundayRange: String,
    val sundayStatus: String
)

data class AppUsageGuideSection(
    val id: String,
    val title: String,
    val summary: String,
    val highlights: List<String>,
    val icon: DrawableResource,
)
