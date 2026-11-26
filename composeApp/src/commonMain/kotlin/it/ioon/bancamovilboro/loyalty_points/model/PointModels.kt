package it.ioon.bancamovilboro.loyalty_points.model

enum class PointHistoryType { EARNED, REDEEMED }

data class PointProgress(
    val currentPoints: Int,
    val goalPoints: Int,
    val totalAccumulatedPoints: Int,
    val loanPaymentProgressPercentage: Float = 0f,
    val currentLoanCreditNumber: Int? = null,
    val paidInstallmentsCount: Int = 0,
    val totalInstallmentsCount: Int = 0,
    val earnedPointsFromCurrentLoan: Double = 0.0,
    val totalBonusPointsFromCurrentLoan: Double = 0.0,
) {
    val progressPercentage: Float
        get() = loanPaymentProgressPercentage.coerceIn(0f, 1f)
    
    val remainingForGoal: Int
        get() = (goalPoints - currentPoints).coerceAtLeast(0)
}

data class PointHistoryItem(
    val title: String,
    val date: String,
    val pointsValue: Int? = null,
    val type: PointHistoryType = PointHistoryType.EARNED,
    val subtitle: String,
    val programName: String = "—",
    val earnedPoints: Double = 0.0,
    val percentage: Int = 0,
    val percentageIsRed: Boolean = false,
    val disbursementId: String = "",
    val installmentPoints: List<CreditInstallmentPointItem> = emptyList(),
)

data class CreditInstallmentPointItem(
    val cuotaNumber: Int? = null,
    val date: String = "—",
    val paymentAmount: String = "C$0",
    val earnedPoints: Double = 0.0,
)

data class PaymentHistoryItem(
    val title: String,
    val date: String,
    val amount: String,
    val isSuccess: Boolean,
    val fechaPagoFormatted: String? = null,
    val fechaUltPagoFormatted: String? = null,
    val cuotaNumber: Int? = null,
    val creditNumber: Int? = null,
)
