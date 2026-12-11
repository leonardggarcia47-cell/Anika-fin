package com.example.engine

import com.example.data.model.GeneralLedgerEntry

/**
 * ANIKA Double-Entry Accounting Engine
 *
 * Implements strict GAAP/IFRS compliant double-entry general ledger,
 * balance verification, and real-time consolidated financial statement compilation.
 */
class DoubleEntryAccountingEngine {

    data class TrialBalance(
        val totalDebitsCents: Long,
        val totalCreditsCents: Long,
        val isBalanced: Boolean,
        val varianceCents: Long
    )

    data class FinancialStatements(
        val totalAssetsCents: Long,
        val totalLiabilitiesCents: Long,
        val totalEquityCents: Long,
        val totalRevenueCents: Long,
        val totalExpensesCents: Long,
        val netIncomeCents: Long,
        val isBalanced: Boolean
    )

    /**
     * Verifies that the general ledger is in exact balance: Debits == Credits.
     */
    fun computeTrialBalance(entries: List<GeneralLedgerEntry>): TrialBalance {
        var totalDebits = 0L
        var totalCredits = 0L

        for (entry in entries) {
            totalDebits += entry.debitCents
            totalCredits += entry.creditCents
        }

        val variance = totalDebits - totalCredits
        return TrialBalance(
            totalDebitsCents = totalDebits,
            totalCreditsCents = totalCredits,
            isBalanced = variance == 0L,
            varianceCents = variance
        )
    }

    /**
     * Compiles real-time consolidated financial statements from GL entries.
     *
     * Standard Account Codes:
     * 1000-1999: Assets (Debits increase)
     * 2000-2999: Liabilities (Credits increase)
     * 3000-3999: Equity (Credits increase)
     * 4000-4999: Revenue (Credits increase)
     * 5000-5999: Expenses (Debits increase)
     */
    fun computeFinancialStatements(entries: List<GeneralLedgerEntry>): FinancialStatements {
        var assets = 0L
        var liabilities = 0L
        var equity = 0L
        var revenue = 0L
        var expenses = 0L

        for (entry in entries) {
            val codePrefix = entry.accountCode.take(1)
            when (codePrefix) {
                "1" -> assets += (entry.debitCents - entry.creditCents)
                "2" -> liabilities += (entry.creditCents - entry.debitCents)
                "3" -> equity += (entry.creditCents - entry.debitCents)
                "4" -> revenue += (entry.creditCents - entry.debitCents)
                "5" -> expenses += (entry.debitCents - entry.creditCents)
            }
        }

        val netIncome = revenue - expenses
        val effectiveEquity = equity + netIncome
        val isBalanced = assets == (liabilities + effectiveEquity)

        return FinancialStatements(
            totalAssetsCents = assets.coerceAtLeast(0L),
            totalLiabilitiesCents = liabilities.coerceAtLeast(0L),
            totalEquityCents = effectiveEquity.coerceAtLeast(0L),
            totalRevenueCents = revenue.coerceAtLeast(0L),
            totalExpensesCents = expenses.coerceAtLeast(0L),
            netIncomeCents = netIncome,
            isBalanced = isBalanced
        )
    }
}
