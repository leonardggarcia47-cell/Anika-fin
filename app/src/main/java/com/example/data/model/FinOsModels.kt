package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ANIKA INC FinOS - Core Multi-Entity Model
 */
@Entity(tableName = "business_entities")
data class BusinessEntity(
    @PrimaryKey val id: String,
    val legalName: String,
    val jurisdiction: String,
    val entityType: String, // "PARENT_CORP", "SUBSIDIARY", "SPECIAL_PURPOSE_VEHICLE", "PARTNER"
    val status: String = "ACTIVE",
    val treasuryTargetCents: Long = 100_000_00L,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Banking and Treasury accounts (Internal ledger accounts and connected bank mirrors)
 */
@Entity(tableName = "banking_accounts")
data class BankingAccount(
    @PrimaryKey val id: String,
    val entityId: String,
    val accountName: String,
    val accountNumberMask: String,
    val routingNumberMask: String,
    val accountType: String, // "OPERATING", "TREASURY", "ESCROW", "SETTLEMENT", "REVENUE_COLLECTION"
    val currency: String = "USD",
    val ledgerBalanceCents: Long = 0L,
    val availableBalanceCents: Long = 0L,
    val isExternal: Boolean = false,
    val externalProvider: String = "INTERNAL_ANIKA_VAULT",
    val status: String = "OPEN",
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Universal Transaction Orchestration record
 */
@Entity(tableName = "universal_transactions")
data class UniversalTransaction(
    @PrimaryKey val id: String,
    val txHash: String,
    val originatingEntityId: String,
    val counterparty: String,
    val category: String, // "BANKING_TRANSFER", "COMMERCE_BILLING", "PAYMENT_EXECUTION", "BASE_TOKENIZATION", "COLLATERAL_PLEDGE", "CAPITAL_DISBURSEMENT", "CAPITAL_REPAYMENT", "REVENUE_DISTRIBUTION"
    val amountCents: Long,
    val currency: String = "USD",
    val authType: String = "FOUNDER_MFA", // "FOUNDER_MFA", "SYSTEM_AUTOMATED", "DUAL_CONTROL"
    val executionProvider: String = "ANIKA_INTERNAL_ENGINE",
    val executionReference: String = "",
    val settlementStatus: String = "SETTLED", // "PENDING", "EXECUTED", "SETTLED", "RECONCILED", "FAILED"
    val accountingPosted: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

/**
 * Double-Entry General Ledger journal entries
 */
@Entity(tableName = "general_ledger_entries")
data class GeneralLedgerEntry(
    @PrimaryKey val id: String,
    val txId: String,
    val entryNumber: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val accountCode: String, // e.g. "1010-CASH", "1020-TREASURY", "1200-AR", "2010-AP", "3000-EQUITY", "4010-IP_REVENUE", "5010-PLATFORM_EXPENSE"
    val accountName: String,
    val debitCents: Long = 0L,
    val creditCents: Long = 0L,
    val entityId: String,
    val description: String,
    val isReconciled: Boolean = true
)

/**
 * Commerce Customers & Subscribers
 */
@Entity(tableName = "commerce_customers")
data class CommerceCustomer(
    @PrimaryKey val id: String,
    val entityId: String,
    val name: String,
    val email: String,
    val tier: String = "ENTERPRISE", // "STANDARD", "PRO", "ENTERPRISE", "INSTITUTIONAL"
    val activeSubscriptionsCount: Int = 1,
    val totalSpendCents: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Subscriptions & Usage-based billing
 */
@Entity(tableName = "commerce_subscriptions")
data class CommerceSubscription(
    @PrimaryKey val id: String,
    val customerId: String,
    val entityId: String,
    val planName: String,
    val billingInterval: String = "MONTHLY", // "MONTHLY", "ANNUAL", "USAGE_METERED"
    val amountCents: Long,
    val currency: String = "USD",
    val status: String = "ACTIVE", // "ACTIVE", "PAST_DUE", "CANCELLED", "PAUSED"
    val currentPeriodStart: Long = System.currentTimeMillis(),
    val currentPeriodEnd: Long = System.currentTimeMillis() + 30L * 24 * 3600 * 1000,
    val usageMeterUnits: Long = 0L,
    val autoRenew: Boolean = true
)

/**
 * Invoicing & Revenue Recognition
 */
@Entity(tableName = "commerce_invoices")
data class CommerceInvoice(
    @PrimaryKey val id: String,
    val subscriptionId: String,
    val customerId: String,
    val customerName: String,
    val invoiceNumber: String,
    val amountDueCents: Long,
    val amountPaidCents: Long = 0L,
    val status: String = "ISSUED", // "DRAFT", "ISSUED", "PAID", "REFUNDED"
    val dueDate: Long = System.currentTimeMillis() + 14L * 24 * 3600 * 1000,
    val paidDate: Long? = null,
    val revenueRecognized: Boolean = false,
    val recognizedAt: Long? = null
)

/**
 * ANIKA CAPITAL Facilities & Agreements
 */
@Entity(tableName = "capital_facilities")
data class CapitalFacility(
    @PrimaryKey val id: String,
    val facilityNumber: String,
    val borrowerEntity: String,
    val counterpartyName: String,
    val facilityType: String, // "IP_BACKED_CREDIT", "TERM_FINANCING", "ROYALTY_ADVANCE", "LIQUIDITY_BRIDGE"
    val principalCents: Long,
    val interestRateBps: Int, // e.g. 650 = 6.50%
    val disbursedCents: Long,
    val repaidCents: Long = 0L,
    val outstandingCents: Long,
    val maturityDate: Long,
    val collateralAssetId: String,
    val status: String = "ACTIVE", // "UNDERWRITING", "ACTIVE", "PAID_IN_FULL", "DEFAULT"
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Repayment schedules for Capital facilities
 */
@Entity(tableName = "capital_repayments")
data class CapitalRepayment(
    @PrimaryKey val id: String,
    val facilityId: String,
    val installmentNumber: Int,
    val dueDate: Long,
    val principalDueCents: Long,
    val interestDueCents: Long,
    val totalDueCents: Long,
    val paidCents: Long = 0L,
    val status: String = "UPCOMING", // "UPCOMING", "PAID", "OVERDUE"
    val paidAt: Long? = null,
    val paymentTxId: String? = null
)

/**
 * IP Collateral Asset Registry (Base Chain Tokenized Eligible Assets)
 */
@Entity(tableName = "ip_collateral_assets")
data class IpCollateralAsset(
    @PrimaryKey val id: String,
    val title: String,
    val creatorOrOwner: String,
    val category: String, // "MUSIC_CATALOG", "SOFTWARE_IP", "TRADEMARK", "PATENT_PORTFOLIO", "ANIMATED_WORLD"
    val declaredValuationCents: Long,
    val verifiedValuationCents: Long,
    val tokenContractAddress: String = "0x8453a11111111111111111111111111111111111",
    val tokenId: String,
    val tokenStandard: String = "ERC721", // "ERC721", "ERC1155"
    val chainId: Long = 8453L, // Base Mainnet
    val royaltyBps: Int = 500, // 5% EIP-2981 royalty
    val isPledged: Boolean = false,
    val pledgedToFacilityId: String? = null,
    val uccFilingNumber: String? = null,
    val perfectionStatus: String = "ATTACHED", // "UNPERFECTED", "ATTACHED", "PERFECTED", "RELEASED"
    val annualRoyaltyCents: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * UCC Article 9 Financing Statements (UCC-1 / UCC-3) with Multi-State & 7-State Tracking
 */
@Entity(tableName = "ucc_filing_records")
data class UccFilingRecord(
    @PrimaryKey val id: String,
    val filingNumber: String,
    val filingType: String = "UCC_1", // "UCC_1", "UCC_3_AMENDMENT", "UCC_3_CONTINUATION", "UCC_3_TERMINATION"
    val debtorName: String,
    val securedPartyName: String = "ANIKA CAPITAL LLC",
    val jurisdictionCode: String, // "WA_DOL", "GA_GSCCCA", "NY_DOS", "DE_SOS"
    val collateralSummary: String,
    val statutoryFeeCents: Long = 2500L, // $25.00
    val status: String = "RECORDED", // "DRAFT", "VALIDATED", "SUBMITTED", "RECORDED", "AMENDED", "LAPSED", "TERMINATED"
    val filingDate: Long = System.currentTimeMillis(),
    val lapseDate: Long = System.currentTimeMillis() + 5L * 365 * 24 * 3600 * 1000, // 5-year statutory period
    val acknowledgmentReceiptUrl: String = "",
    val collateralAssetId: String = "",
    // 7-State UCC Article 9 Perfection Matrix
    val ownershipStatus: String = "VERIFIED", // "VERIFIED", "PENDING", "DISPUTED"
    val attachmentStatus: String = "ATTACHED", // "ATTACHED", "UNATTACHED"
    val perfectionStatus: String = "PERFECTED", // "PERFECTED", "TEMPORARY", "UNPERFECTED", "RELEASED"
    val priorityStatus: String = "FIRST_LIEN", // "FIRST_LIEN", "JUNIOR", "SUBORDINATED"
    val filingAcceptanceStatus: String = "ACCEPTED", // "ACCEPTED", "PENDING_REVIEW", "REJECTED"
    val fundingStatus: String = "SETTLED", // "SETTLED", "ESCROW_HELD", "UNFUNDED"
    val releaseStatus: String = "ACTIVE_LIEN", // "ACTIVE_LIEN", "PARTIAL_RELEASE", "TERMINATED"
    val verificationDigest: String = "",
    val onChainAnchorRef: String = "",
    val lastVerifiedAt: Long? = null
)

/**
 * META MUSE Intelligence Engine Event Log
 */
@Entity(tableName = "meta_muse_agent_logs")
data class MetaMuseAgentLog(
    @PrimaryKey val id: String,
    val agentName: String = "META_MUSE_FINOS_COORDINATOR",
    val operationType: String, // "TREASURY_REBALANCE", "RECONCILIATION_SCAN", "COLLATERAL_VALUATION", "FRAUD_CHECK", "PAYMENT_ROUTING"
    val summary: String,
    val decision: String, // "APPROVED", "FLAGGED", "AUTOMATED_EXECUTION", "REQUIRES_FOUNDER_MFA"
    val confidenceScore: Float = 0.98f,
    val timestamp: Long = System.currentTimeMillis(),
    val authorizedBy: String = "FOUNDER_LEONARD_GARCIA"
)
