package it.ioon.bancamovilboro.my_loans.apply_for_a_loan.model

data class LoanApplicationForm(
    val amount: String = "5000",
    val selectedTermMonths: Int = 3,
    val purpose: String = "",
    val acceptsTerms: Boolean = false
)

data class LoanCalculationResult(
    val requestedAmount: String,
    val interestRate: String,
    val term: String,
    val monthlyPayment: String,
    val totalToPay: String
)
