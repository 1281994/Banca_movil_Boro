package it.ioon.bancamovilboro.notifications.model

import kotlinx.serialization.Serializable

enum class NotificationType {
    PAYMENT_SUCCESS,
    POINTS_EARNED,
    LOAN_APPROVED,
    PAYMENT_REMINDER,
    REWARD_AVAILABLE,
}

@Serializable
data class AppNotification(
    val dedupKey: String,
    val id: Int,
    val type: NotificationType,
    val title: String,
    val description: String,
    val timeAgo: String,
    val isRead: Boolean,
)
