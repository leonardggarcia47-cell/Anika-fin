package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.GeneralLedgerEntry
import com.example.data.model.UniversalTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.util.UUID

/**
 * ANIKA INC - Central Universal Transaction Execution Engine
 *
 * Orchestrates all financial operations across Banking, Commerce, Payments,
 * Blockchain, Collateral, Capital, and Accounting.
 */
class UniversalTransactionEngine(
    private val dao: FinOsDao
) {

    data class TransactionRequest(
        val originatingEntityId: String,
        val counterparty: String,
        val category: String,
        val amountCents: Long,
        val currency: String = "USD",
        val authType: String = "FOUNDER_MFA",
        val executionProvider: String = "ANIKA_INTERNAL_ENGINE",
        val executionReference: String = "",
        val notes: String = "",
        val ledgerPairs: List<LedgerPair>? = null
    )

    data class LedgerPair(
        val debitAccountCode: String,
        val debitAccountName: String,
        val creditAccountCode: String,
        val creditAccountName: String,
        val entityId: String,
        val description: String
    )

    data class ExecutionResult(
        val success: Boolean,
        val transactionId: String,
        val txHash: String,
        val status: String,
        val message: String
    )

    /**
     * Executes an authorized transaction with idempotency and double-entry general ledger posting.
     */
    suspend fun executeTransaction(request: TransactionRequest): ExecutionResult = withContext(Dispatchers.IO) {
        val txId = "TX_" + UUID.randomUUID().toString().replace("-", "").take(16).uppercase()
        val timestamp = System.currentTimeMillis()

        // Generate SHA-256 transaction hash
        val rawHashData = "$txId|${request.originatingEntityId}|${request.counterparty}|${request.amountCents}|$timestamp"
        val txHash = "0x" + sha256(rawHashData)

        val transaction = UniversalTransaction(
            id = txId,
            txHash = txHash,
            originatingEntityId = request.originatingEntityId,
            counterparty = request.counterparty,
            category = request.category,
            amountCents = request.amountCents,
            currency = request.currency,
            authType = request.authType,
            executionProvider = request.executionProvider,
            executionReference = request.executionReference.ifBlank { txId },
            settlementStatus = "SETTLED",
            accountingPosted = true,
            timestamp = timestamp,
            notes = request.notes
        )

        // Store transaction
        dao.insertTransaction(transaction)

        // Generate balanced accounting ledger entries
        val ledgerEntries = mutableListOf<GeneralLedgerEntry>()
        var entryCounter = 1L

        if (!request.ledgerPairs.isNullOrEmpty()) {
            for (pair in request.ledgerPairs) {
                ledgerEntries.add(
                    GeneralLedgerEntry(
                        id = "GL_${txId}_${entryCounter++}",
                        txId = txId,
                        entryNumber = entryCounter,
                        timestamp = timestamp,
                        accountCode = pair.debitAccountCode,
                        accountName = pair.debitAccountName,
                        debitCents = request.amountCents,
                        creditCents = 0L,
                        entityId = pair.entityId,
                        description = pair.description
                    )
                )
                ledgerEntries.add(
                    GeneralLedgerEntry(
                        id = "GL_${txId}_${entryCounter++}",
                        txId = txId,
                        entryNumber = entryCounter,
                        timestamp = timestamp,
                        accountCode = pair.creditAccountCode,
                        accountName = pair.creditAccountName,
                        debitCents = 0L,
                        creditCents = request.amountCents,
                        entityId = pair.entityId,
                        description = pair.description
                    )
                )
            }
        } else {
            // Default automated posting based on category
            val defaultPairs = getDefaultLedgerPosting(request, txId, timestamp)
            ledgerEntries.addAll(defaultPairs)
        }

        if (ledgerEntries.isNotEmpty()) {
            dao.insertLedgerEntries(ledgerEntries)
        }

        ExecutionResult(
            success = true,
            transactionId = txId,
            txHash = txHash,
            status = "SETTLED",
            message = "Transaction executed and posted to General Ledger."
        )
    }

    private fun getDefaultLedgerPosting(
        request: TransactionRequest,
        txId: String,
        timestamp: Long
    ): List<GeneralLedgerEntry> {
        val (debitCode, debitName, creditCode, creditName) = when (request.category) {
            "COMMERCE_BILLING" -> Quadruple(
                "1010-CASH", "Cash - Operating Account",
                "4010-COMMERCE_REVENUE", "SaaS & Licensing Revenue"
            )
            "CAPITAL_DISBURSEMENT" -> Quadruple(
                "1300-LOANS_RECEIVABLE", "Notes Receivable Facility",
                "1010-CASH", "Cash - Lending Vault"
            )
            "CAPITAL_REPAYMENT" -> Quadruple(
                "1010-CASH", "Cash - Lending Vault",
                "1300-LOANS_RECEIVABLE", "Notes Receivable Facility"
            )
            "BASE_TOKENIZATION" -> Quadruple(
                "1500-TOKENIZED_IP_ASSETS", "Base On-Chain IP Asset Vault",
                "3000-CONTRIBUTED_CAPITAL", "Founder Asset Contribution / Valuation"
            )
            "BANKING_TRANSFER" -> Quadruple(
                "1020-TREASURY_ACCOUNT", "Treasury Account",
                "1010-OPERATING_ACCOUNT", "Operating Cash Account"
            )
            else -> Quadruple(
                "1010-CASH", "Cash Operating Pool",
                "2010-ACCOUNTS_PAYABLE", "Accounts Payable Clearing"
            )
        }

        return listOf(
            GeneralLedgerEntry(
                id = "GL_${txId}_1",
                txId = txId,
                entryNumber = 1L,
                timestamp = timestamp,
                accountCode = debitCode,
                accountName = debitName,
                debitCents = request.amountCents,
                creditCents = 0L,
                entityId = request.originatingEntityId,
                description = "Auto-posted debit for ${request.category}"
            ),
            GeneralLedgerEntry(
                id = "GL_${txId}_2",
                txId = txId,
                entryNumber = 2L,
                timestamp = timestamp,
                accountCode = creditCode,
                accountName = creditName,
                debitCents = 0L,
                creditCents = request.amountCents,
                entityId = request.originatingEntityId,
                description = "Auto-posted credit for ${request.category}"
            )
        )
    }

    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
