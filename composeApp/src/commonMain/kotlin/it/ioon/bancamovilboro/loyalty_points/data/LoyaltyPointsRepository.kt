package it.ioon.bancamovilboro.loyalty_points.data

import it.ioon.bancamovilboro.loyalty_points.model.*

object LoyaltyPointsRepository {
    fun getPointProgress(): PointProgress {
        return PointProgress(
            currentPoints = 1250,
            goalPoints = 1500,
            totalAccumulatedPoints = 1250
        )
    }

    fun getPointHistory(): List<PointHistoryItem> {
        return listOf(
            PointHistoryItem(
                title = "Pago de Microcrédito",
                date = "15 Mar 2026",
                pointsValue = 50,
                type = PointHistoryType.EARNED,
                subtitle = "Puntos ganados"
            ),
            PointHistoryItem(
                title = "Canje de Red...",
                date = "10 Mar 2026",
                pointsValue = -250,
                type = PointHistoryType.REDEEMED,
                subtitle = "Puntos canjeados"
            ),
            PointHistoryItem(
                title = "Pago de Servicio",
                date = "05 Mar 2026",
                pointsValue = 20,
                type = PointHistoryType.EARNED,
                subtitle = "Puntos ganados"
            )
        )
    }

    fun getPaymentHistory(): List<PaymentHistoryItem> {
        return listOf(
            PaymentHistoryItem(
                title = "Pago de Microcrédito",
                date = "15 Mar 2026",
                amount = "C$500.00",
                isSuccess = true
            ),
            PaymentHistoryItem(
                title = "Pago...",
                date = "01 Mar",
                amount = "C$500.00",
                isSuccess = true
            ),
            PaymentHistoryItem(
                title = "Recarga Movistar",
                date = "28 Feb",
                amount = "C$100.00",
                isSuccess = true
            )
        )
    }
}
