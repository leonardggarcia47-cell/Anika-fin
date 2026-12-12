package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persistent configuration and live health state for commercial, government, webhook-bridge,
 * and on-chain UCC Article 9 verification adapters. Raw secrets/keys are never persisted in Room.
 */
@Entity(tableName = "ucc_verification_adapters")
data class UccVerificationAdapterEntity(
    @PrimaryKey val adapterId: String,
    val displayName: String,
    val adapterCategory: String = "GOVERNMENT", // "GOVERNMENT", "COMMERCIAL", "ONCHAIN_ANCHOR"
    val jurisdictionCode: String, // "WA_DOL", "GA_GSCCCA", "NY_DOS", "DE_SOS", "MULTI_STATE_CSC", "MULTI_STATE_CT", "WA_NEXUS", "BASE_8453"
    val protocolType: String,     // "B2G_XML_HTTPS", "SOAP_1_1_TLS", "XML_2025_AUTH", "SOS_DIRECT_API", "REST_JSON_TLS", "REST_XML_TLS", "WEBHOOK_HMAC_SHA256", "JSON_RPC_READONLY"
    val endpointUrl: String,
    val authScheme: String,       // "SUBSCRIBER_API_KEY", "VENDOR_TOKEN", "DRAWDOWN_BASIC_AUTH", "ENTITY_CERT", "OAUTH2_CLIENT_CREDENTIALS", "API_KEY_MTLS", "HMAC_SHA256_SECRET", "READ_ONLY_RPC"
    val credentialStatus: String = "CONFIGURATION_REQUIRED", // "CONFIGURED", "CONFIGURATION_REQUIRED", "READ_ONLY_ACTIVE"
    val environmentMode: String = "SANDBOX", // "SANDBOX", "PRODUCTION"
    val webhookIngressUrl: String = "/api/v1/nexus/ucc-ingest",
    val hmacHeaderName: String = "X-Muse-Signature",
    val timeoutSeconds: Int = 15,
    val tlsStrictMode: Boolean = true,
    val isEnabled: Boolean = true,
    val supportsFilingSubmission: Boolean = true,
    val supportsDebtorSearch: Boolean = true,
    val supportsReceiptVerification: Boolean = true,
    val statutoryFeeCents: Long = 2500L,
    val lastVerifiedAt: Long? = null,
    val lastHealthStatus: String = "STANDBY_CONFIG_REQUIRED", // "VERIFIED", "RPC_ONLINE", "STANDBY_CONFIG_REQUIRED", "DISABLED", "UNREACHABLE"
    val lastDiagnosticMessage: String = "Awaiting subscriber/vendor credential binding or on-demand check."
)

/**
 * Deterministic Asset Capitalization Ledger entry produced by the Meta Muse UCC Connect ->
 * Anika Nexus ingestion pipeline (`ucc.filing.verified`).
 */
@Entity(tableName = "nexus_capitalization_ledger")
data class NexusCapitalizationEntryEntity(
    @PrimaryKey val eventId: String,
    val eventType: String, // "ucc.filing.verified"
    val eventTimestampIso: String,
    val stateCode: String,
    val filingOffice: String,
    val filingNumber: String,
    val filingType: String,
    val filingDateIso: String,
    val lapseDateIso: String,
    val debtorLegalName: String,
    val debtorEntityType: String,
    val debtorJurisdiction: String,
    val securedPartyLegalName: String,
    val assigneePartner: String?,
    val assetId: String,
    val assetClass: String,
    val collateralDescription: String,
    val appraisedValueCents: Long,
    val lienPriority: Int,
    val encumbranceStatus: String, // "ENCUMBERED_FIRST_LIEN", "ASSIGNED", "RELEASED"
    val officialReceiptUrl: String,
    val receiptSha256: String,
    val canonicalKeccak256: String,
    val hmacSignature: String,
    val baseTxHash: String,
    val baseReceiptStatus: String, // "0x1_VERIFIED", "LOCAL_ANCHOR_STAGED", "PENDING_RPC"
    val compiledDossierJson: String,
    val ingestedAt: Long = System.currentTimeMillis()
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
    val actionType: String,       // "STATE_TRANSITION", "ADAPTER_HEALTH_CHECK", "RECEIPT_VERIFY", "ONCHAIN_ANCHOR_CHECK", "WRITE_GATE_APPROVAL", "LTV_GUARDRAIL_CHECK", "ENDPOINT_CONFIG", "NEXUS_INGEST"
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
    val actionType: String, // "RECORD_UCC1", "RECORD_STAGED", "FILE_UCC3_CONTINUATION", "FILE_UCC3_AMENDMENT", "FILE_UCC3_TERMINATION", "DISPATCH_NEXUS_WEBHOOK"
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

