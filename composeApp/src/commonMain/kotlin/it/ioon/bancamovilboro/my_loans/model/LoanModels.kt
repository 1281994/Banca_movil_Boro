package it.ioon.bancamovilboro.my_loans.model

data class LoanSummary(
    val totalBalance: String,
    val activeLoansCount: Int,
    val nextPaymentAmount: String
)

data class ActiveLoan(
    val id: String,
    val programa: String,
    val loanNumber: String,
    val interestRate: String,
    val totalAmount: String,
    val paidAmount: String,
    val diasMora: Int = 0,
    val paidInstallments: Int,
    val totalInstallments: Int,
    val nextPayment: NextPaymentInfo,
    val isCompleted: Boolean = false,
)

data class NextPaymentInfo(
    val date: String,
    val amount: String,
    val daysRemaining: Int
)

data class HistoricalLoan(
    val id: String,
    val programa: String,
    val loanNumber: String,
    val amount: String,
    val completionDate: String,
    val status: String = "Completado"
)
