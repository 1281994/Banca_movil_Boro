package it.ioon.bancamovilboro.home.data

import it.ioon.bancamovilboro.all_rewards.data.AllRewardsApiService
import it.ioon.bancamovilboro.home.model.*
import kotlinx.coroutines.delay

/**
 * Stub del servicio HTTP del módulo Home. Reemplazar con Ktor cuando el backend esté disponible.
 */
class HomeApiService(
    private val rewardsApi: AllRewardsApiService = AllRewardsApiService(),
) {

    suspend fun getHomeData(userId: String): HomeData {
        delay(800L)
        val rewardProducts = rewardsApi.getRewards()

        return HomeData(
            loyaltyPoints = 1_250,
            pointsThisMonth = 50,
            rewardProducts = rewardProducts,
            recentPayments =
                listOf(
                    Payment(
                        id = "p1",
                        description = "Pago de Microcrédito",
                        date = "15 Mar 2026",
                        amount = "C\$500.00",
                        status = PaymentStatus.SUCCESS,
                    ),
                    Payment(
                        id = "p2",
                        description = "Pago de Microcrédito",
                        date = "01 Mar 2026",
                        amount = "C\$500.00",
                        status = PaymentStatus.SUCCESS,
                    ),
                    Payment(
                        id = "p3",
                        description = "Pago de Microcrédito",
                        date = "15 Feb 2026",
                        amount = "C\$500.00",
                        status = PaymentStatus.PENDING,
                    ),
                ),
        )
    }
}
