package it.ioon.bancamovilboro.notifications.data

import it.ioon.bancamovilboro.all_rewards.data.AllRewardsCatalog
import it.ioon.bancamovilboro.auth.UserSessionCache
import it.ioon.bancamovilboro.loyalty_points.data.formatLoyaltyPoints
import it.ioon.bancamovilboro.notifications.model.AppNotification
import it.ioon.bancamovilboro.notifications.model.NotificationType
import kotlin.math.abs

internal object RewardAvailableNotificationBuilder {

    fun build(loyaltyPoints: Int = UserSessionCache.loyaltyPoints): List<AppNotification> {
        if (loyaltyPoints <= 0) return emptyList()

        val bestAffordable =
            AllRewardsCatalog
                .products()
                .filter { it.isAvailable && loyaltyPoints >= it.points }
                .maxByOrNull { it.points }
                ?: return emptyList()

        val key = rewardKey(bestAffordable.id)
        val pointsLabel = formatLoyaltyPoints(loyaltyPoints.toDouble())

        return listOf(
            AppNotification(
                dedupKey = key,
                id = stableNotificationId(key),
                type = NotificationType.REWARD_AVAILABLE,
                title = "Recompensa disponible",
                description =
                    "Con tus $pointsLabel puntos podés canjear: ${bestAffordable.title}.",
                timeAgo = "Hoy",
                isRead = false,
            ),
        )
    }

    private fun rewardKey(productId: String): String = "reward_available|$productId"

    private fun stableNotificationId(key: String): Int {
        val hash = key.hashCode()
        return if (hash == Int.MIN_VALUE) Int.MAX_VALUE else abs(hash)
    }
}
