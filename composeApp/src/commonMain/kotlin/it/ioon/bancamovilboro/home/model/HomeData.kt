package it.ioon.bancamovilboro.home.model

import it.ioon.bancamovilboro.all_rewards.model.RewardProduct

data class HomeData(
    val loyaltyPoints: Int,
    val pointsThisMonth: Int,
    val rewardProducts: List<RewardProduct>,
    val recentPayments: List<Payment>,
)
