package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.CommerceCustomer
import com.example.data.model.CommerceInvoice
import com.example.data.model.CommerceSubscription
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * ANIKA Commerce & Revenue Engine
 *
 * Subscriptions, recurring billing, usage metering, and revenue recognition.
 */
class CommerceRevenueEngine(
    private val dao: FinOsDao,
    private val txEngine: UniversalTransactionEngine
) {

    data class BillingResult(
        val success: Boolean,
        val message: String,
        val invoiceId: String? = null,
        val txId: String? = null
    )

    /**
     * Creates a customer and establishes an active subscription.
     */
    suspend fun createCustomerAndSubscription(
        entityId: String,
        name: String,
        email: String,
        planName: String,
        billingInterval: String,
        amountCents: Long
    ): Pair<CommerceCustomer, CommerceSubscription> = withContext(Dispatchers.IO) {
        val customerId = "CUST_" + UUID.randomUUID().toString().take(8).uppercase()
        val customer = CommerceCustomer(
            id = customerId,
            entityId = entityId,
            name = name,
            email = email,
            tier = if (amountCents > 10_000_00L) "INSTITUTIONAL" else "ENTERPRISE",
            activeSubscriptionsCount = 1,
            totalSpendCents = 0L
        )
        dao.insertCustomer(customer)

        val subId = "SUB_" + UUID.randomUUID().toString().take(8).uppercase()
        val subscription = CommerceSubscription(
            id = subId,
            customerId = customerId,
            entityId = entityId,
            planName = planName,
            billingInterval = billingInterval,
            amountCents = amountCents,
            status = "ACTIVE"
        )
        dao.insertSubscription(subscription)

        Pair(customer, subscription)
    }

    /**
     * Issues an invoice and collects payment through the universal transaction rail.
     */
    suspend fun issueAndCollectInvoice(
        subscription: CommerceSubscription,
        customer: CommerceCustomer
    ): BillingResult = withContext(Dispatchers.IO) {
        val invoiceNumber = "INV-2026-" + (1000..9999).random()
        val invoiceId = "INV_" + UUID.randomUUID().toString().take(8).uppercase()
        val timestamp = System.currentTimeMillis()

        val invoice = CommerceInvoice(
            id = invoiceId,
            subscriptionId = subscription.id,
            customerId = customer.id,
            customerName = customer.name,
            invoiceNumber = invoiceNumber,
            amountDueCents = subscription.amountCents,
            amountPaidCents = subscription.amountCents,
            status = "PAID",
            paidDate = timestamp,
            revenueRecognized = true,
            recognizedAt = timestamp
        )
        dao.insertInvoice(invoice)

        // Execute transaction and post to revenue recognition accounts
        val txResult = txEngine.executeTransaction(
            UniversalTransactionEngine.TransactionRequest(
                originatingEntityId = subscription.entityId,
                counterparty = customer.name,
                category = "COMMERCE_BILLING",
                amountCents = subscription.amountCents,
                currency = subscription.currency,
                executionProvider = "COMMERCIAL_MERCHANT_RAIL",
                executionReference = invoiceNumber,
                notes = "Subscription auto-collection for ${subscription.planName} (${customer.name})",
                ledgerPairs = listOf(
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "1010-CASH",
                        debitAccountName = "Operating Cash Clearing",
                        creditAccountCode = "4010-COMMERCE_REVENUE",
                        creditAccountName = "Subscription & Licensing Revenue",
                        entityId = subscription.entityId,
                        description = "SaaS Revenue Recognized for $invoiceNumber"
                    )
                )
            )
        )

        // Update customer spend
        dao.insertCustomer(customer.copy(totalSpendCents = customer.totalSpendCents + subscription.amountCents))

        BillingResult(
            success = true,
            message = "Invoice $invoiceNumber ($${subscription.amountCents / 100.0}) collected and revenue recognized.",
            invoiceId = invoiceId,
            txId = txResult.transactionId
        )
    }
}
