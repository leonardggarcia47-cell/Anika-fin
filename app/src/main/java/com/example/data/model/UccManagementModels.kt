package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persistent configuration and live health state for jurisdictional and on-chain
 * UCC Article 9 verification adapters. Raw secrets/keys are never persisted in Room.
 */
@Entity(tableName = "ucc_verification_adapters")
data class UccVerificationAdapterEntity(
    @PrimaryKey val adapterId: String,
    val displayName: String,
    val jurisdictionCode: String, // "WA_DOL", "GA_GSCCCA", "NY_DOS", "DE_SOS", "BASE_8453"
    val protocolType: String,     // "B2G_XML_HTTPS", "SOAP_1_1_TLS", "XML_2025_AUTH", "SOS_DIRECT_API", "JSON_RPC_READONLY"
    val endpointUrl: String,
    val authScheme: String,       // "SUBSCRIBER_API_KEY", "VENDOR_TOKEN", "DRAWDOWN_BASIC_AUTH", "ENTITY_CERT", "READ_ONLY_RPC"
    val credentialStatus: String = "CONFIGURATION_REQUIRED", // "CONFIGURED", "CONFIGURATION_REQUIRED", "READ_ONLY_ACTIVE"
    val supportsFilingSubmission: Boolean = true,
    val supportsDebtorSearch: Boolean = true,
    val supportsReceiptVerification: Boolean = true,
    val statutoryFeeCents: Long = 2500L,
    val lastVerifiedAt: Long? = null,
    val lastHealthStatus: String = "STANDBY_CONFIG_REQUIRED", // "VERIFIED", "RPC_ONLINE", "STANDBY_CONFIG_REQUIRED", "UNREACHABLE"
    val lastDiagnosticMessage: String = "Awaiting subscriber/vendor credential binding or on-demand check."
)

/**
 * Immutable audit trail for UCC verification checks, state transitions, write-gate approvals,
 * and Base L2 AnikaRWAVerifier read-only RPC inspections.
 */
@Entity(tableName = "ucc_verification_logs")
data class UccVerificationLogEntity(
    @PrimaryKey val id: String,
    val filingNumber: String,
    val adapterId: String,
    val jurisdictionCode: String,
    val actionType: String,       // "STATE_TRANSITION", "ADAPTER_HEALTH_CHECK", "RECEIPT_VERIFY", "ONCHAIN_ANCHOR_CHECK", "WRITE_GATE_APPROVAL", "LTV_GUARDRAIL_CHECK"
    val resultStatus: String,     // "VERIFIED", "RPC_VERIFIED", "CONFIGURATION_REQUIRED", "BLOCKED_WRITE_GATE", "PASSED", "REJECTED"
    val signatureOrDigest: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Pending state-changing action requiring explicit user confirmation under Guardrail #4 (Write Gate).
 */
data class UccWriteGateRequest(
    val requestId: String,
    val actionLabel: String,
    val actionType: String, // "RECORD_UCC1", "FILE_UCC3_CONTINUATION", "FILE_UCC3_AMENDMENT", "FILE_UCC3_TERMINATION"
    val filingId: String?,
    val filingNumber: String,
    val jurisdictionCode: String,
    val debtorName: String,
    val collateralAssetId: String,
    val collateralTitle: String,
    val statutoryFeeCents: Long,
    val targetChainId: Long,
    val targetContract: String = "AnikaRWAVerifier / PurpleMonsterVault",
    val signerIdentity: String = "leonardg.base.eth (0x2E85106E70B556bc88dd36131A2650b1bd81dF16)",
    val amendmentSummary: String = ""
)
