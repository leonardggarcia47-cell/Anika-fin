package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.BankingAccount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * ANIKA Banking & Treasury Engine
 *
 * Multi-entity account balances, internal transfers, sweep rules, and cash monitoring.
 */
class BankingAndTreasuryEngine(
    private val dao: FinOsDao,
    private val txEngine: UniversalTransactionEngine
) {

    data class TransferResult(
        val success: Boolean,
        val message: String,
        val transactionId: String? = null
    )

    /**
     * Executes an authorized transfer between two FinOS accounts.
     */
    suspend fun transferFunds(
        sourceAccountId: String,
        destinationAccountId: String,
        amountCents: Long,
        notes: String = ""
    ): TransferResult = withContext(Dispatchers.IO) {
        if (amountCents <= 0) {
            return@withContext TransferResult(false, "Transfer amount must be positive.")
        }

        val source = dao.getAccountById(sourceAccountId)
            ?: return@withContext TransferResult(false, "Source account not found.")

        val destination = dao.getAccountById(destinationAccountId)
            ?: return@withContext TransferResult(false, "Destination account not found.")

        if (source.availableBalanceCents < amountCents) {
            return@withContext TransferResult(
                false,
                "Insufficient funds in ${source.accountName}. Available: $${source.availableBalanceCents / 100.0}"
            )
        }

        // Deduct from source
        val updatedSource = source.copy(
            ledgerBalanceCents = source.ledgerBalanceCents - amountCents,
            availableBalanceCents = source.availableBalanceCents - amountCents,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateAccount(updatedSource)

        // Credit to destination
        val updatedDest = destination.copy(
            ledgerBalanceCents = destination.ledgerBalanceCents + amountCents,
            availableBalanceCents = destination.availableBalanceCents + amountCents,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateAccount(updatedDest)

        // Execute universal transaction & general ledger entries
        val txResult = txEngine.executeTransaction(
            UniversalTransactionEngine.TransactionRequest(
                originatingEntityId = source.entityId,
                counterparty = destination.accountName,
                category = "BANKING_TRANSFER",
                amountCents = amountCents,
                currency = source.currency,
                executionProvider = if (source.isExternal || destination.isExternal) "COMMERCIAL_BANKING_RAIL" else "ANIKA_INTERNAL_LEDGER",
                executionReference = "${source.accountNumberMask} -> ${destination.accountNumberMask}",
                notes = notes.ifBlank { "Internal transfer from ${source.accountName} to ${destination.accountName}" },
                ledgerPairs = listOf(
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "1020-${destination.accountType}",
                        debitAccountName = destination.accountName,
                        creditAccountCode = "1010-${source.accountType}",
                        creditAccountName = source.accountName,
                        entityId = source.entityId,
                        description = "Inter-account transfer: ${source.accountName} to ${destination.accountName}"
                    )
                )
            )
        )

        TransferResult(
            success = true,
            message = "Successfully transferred $${amountCents / 100.0} from ${source.accountName} to ${destination.accountName}.",
            transactionId = txResult.transactionId
        )
    }

    /**
     * Creates a new banking or treasury account for an entity.
     */
    suspend fun createAccount(
        entityId: String,
        accountName: String,
        accountType: String,
        initialDepositCents: Long = 0L,
        isExternal: Boolean = false,
        externalProvider: String = "INTERNAL_ANIKA_VAULT"
    ): BankingAccount = withContext(Dispatchers.IO) {
        val last4 = (1000..9999).random().toString()
        val account = BankingAccount(
            id = "ACC_" + System.currentTimeMillis(),
            entityId = entityId,
            accountName = accountName,
            accountNumberMask = "••••$last4",
            routingNumberMask = "••••0119",
            accountType = accountType,
            ledgerBalanceCents = initialDepositCents,
            availableBalanceCents = initialDepositCents,
            isExternal = isExternal,
            externalProvider = externalProvider,
            status = "OPEN"
        )
        dao.insertAccount(account)

        if (initialDepositCents > 0) {
            txEngine.executeTransaction(
                UniversalTransactionEngine.TransactionRequest(
                    originatingEntityId = entityId,
                    counterparty = "Initial Capital Funding",
                    category = "BANKING_TRANSFER",
                    amountCents = initialDepositCents,
                    executionProvider = externalProvider,
                    notes = "Initial capitalization for ${account.accountName}"
                )
            )
        }

        account
    }
}
