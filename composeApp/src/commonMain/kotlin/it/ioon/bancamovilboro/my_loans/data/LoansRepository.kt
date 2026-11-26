package it.ioon.bancamovilboro.my_loans.data

import it.ioon.bancamovilboro.my_loans.model.*

object LoansRepository {
    fun getLoanSummary(): LoanSummary {
        return LoanSummary(
            totalBalance = "C$4,400",
            activeLoansCount = 2,
            nextPaymentAmount = "C$500"
        )
    }

    fun getActiveLoans(): List<ActiveLoan> {
        return listOf(
            ActiveLoan(
                id = "1",
                programa = "NORMAL",
                loanNumber = "#12345",
                interestRate = "12%",
                totalAmount = "C$5,000",
                paidAmount = "C$1,500",
                diasMora = 5,
                paidInstallments = 3,
                totalInstallments = 10,
                nextPayment = NextPaymentInfo("01 Abr 2026", "C$500", 15)
            ),
            ActiveLoan(
                id = "2",
                programa = "NORMAL",
                loanNumber = "#12344",
                interestRate = "10%",
                totalAmount = "C$3,000",
                paidAmount = "C$2,100",
                diasMora = -14,
                paidInstallments = 7,
                totalInstallments = 10,
                nextPayment = NextPaymentInfo("15 Abr 2026", "C$300", 29)
            )
        )
    }

    fun getHistoricalLoans(): List<HistoricalLoan> {
        return listOf(
            HistoricalLoan(
                id = "h1",
                programa = "NORMAL",
                loanNumber = "#12343",
                amount = "C$2,000",
                completionDate = "01 Dic 2025"
            )
        )
    }
}
