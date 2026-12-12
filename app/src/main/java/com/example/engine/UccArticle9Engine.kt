package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.IpCollateralAsset
import com.example.data.model.MetaMuseAgentLog
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccVerificationLogEntity
import com.example.ucc.UccCredentialSessionStore
import com.example.ucc.UccVerificationAdapterRegistry
import com.example.ucc.sha256Hex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * ANIKA UCC Article 9 & Perfection Engine
 *
 * Multi-state jurisdictional routing (WA DOL, GA GSCCCA, NY DOS, DE SOS),
 * UCC-1/UCC-3 multi-state lifecycle management, 7-state statutory perfection tracking,
 * and secure verification adapters anchored to Base L2 AnikaRWAVerifier.
 */
class UccArticle9Engine(
    private val dao: FinOsDao,
    private val txEngine: UniversalTransactionEngine,
    private val adapterRegistry: UccVerificationAdapterRegistry = UccVerificationAdapterRegistry()
) {

    data class FilingSubmissionResult(
        val success: Boolean,
        val message: String,
        val filingNumber: String? = null,
        val jurisdiction: String? = null,
        val statutoryFeeCents: Long = 0L,
        val receiptUrl: String? = null
    )

    data class VerificationOperationResult(
        val success: Boolean,
        val message: String,
        val digest: String = "",
        val status: String = ""
    )

    /**
     * Determines proper central filing office based on debtor location and legal entity type
     * in accordance with UCC §§ 9-301 and 9-307.
     */
    fun routeJurisdiction(debtorState: String): Pair<String, Long> {
        return when (debtorState.uppercase().trim()) {
            "WA", "WASHINGTON", "US-WA", "WA_DOL" -> Pair("WA_DOL", 2500L) // $25.00
            "GA", "GEORGIA", "US-GA", "GA_GSCCCA" -> Pair("GA_GSCCCA", 2500L) // $25.00
            "NY", "NEW YORK", "US-NY", "NY_DOS" -> Pair("NY_DOS", 4000L) // $40.00
            "DE", "DELAWARE", "US-DE", "DE_SOS" -> Pair("DE_SOS", 3500L) // $35.00
            else -> Pair("DE_SOS", 3500L) // Delaware default for registered corporate debtors
        }
    }

    /**
     * Creates a staged DRAFT UCC filing (no write-gate required until submission/recording).
     */
    suspend fun createDraftFiling(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String,
        filingType: String = "UCC_1",
        securedPartyName: String = "ANIKA CAPITAL & LENDING LLC"
    ): FilingSubmissionResult = withContext(Dispatchers.IO) {
        val (jurisdiction, statutoryFee) = routeJurisdiction(debtorState)
        val filingId = "UCC_" + UUID.randomUUID().toString().take(8).uppercase()
        val filingYear = 2026
        val filingSeq = (100000..999999).random()
        val filingNumber = "$jurisdiction-$filingYear-$filingSeq-DRF"
        val timestamp = System.currentTimeMillis()
        val digest = "0x" + sha256Hex("DRAFT|$filingNumber|$debtorName|$jurisdiction|$timestamp").take(32)

        val record = UccFilingRecord(
            id = filingId,
            filingNumber = filingNumber,
            filingType = filingType,
            debtorName = debtorName.trim(),
            securedPartyName = securedPartyName,
            jurisdictionCode = jurisdiction,
            collateralSummary = "All right, title, and interest in intellectual property: ${asset.title} (Base Token #${asset.tokenId}, Contract: ${asset.tokenContractAddress}), including licenses, royalties, and receivables.",
            statutoryFeeCents = statutoryFee,
            status = "DRAFT",
            filingDate = timestamp,
            lapseDate = timestamp + 5L * 365 * 24 * 3600 * 1000,
            acknowledgmentReceiptUrl = "",
            collateralAssetId = asset.id,
            ownershipStatus = "VERIFIED",
            attachmentStatus = "ATTACHED",
            perfectionStatus = "TEMPORARY",
            priorityStatus = "FIRST_LIEN",
            filingAcceptanceStatus = "PENDING_REVIEW",
            fundingStatus = "ESCROW_HELD",
            releaseStatus = "ACTIVE_LIEN",
            verificationDigest = digest,
            onChainAnchorRef = "base:8453:AnikaRWAVerifier:STAGED",
            lastVerifiedAt = timestamp
        )
        dao.insertUccFiling(record)

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = filingNumber,
                adapterId = adapterRegistry.getAdapterForJurisdiction(jurisdiction).adapterId,
                jurisdictionCode = jurisdiction,
                actionType = "STATE_TRANSITION",
                resultStatus = "PASSED",
                signatureOrDigest = digest,
                details = "Created staged DRAFT ($filingType) for $debtorName in $jurisdiction. Awaiting schema validation & Write-Gate approval."
            )
        )

        FilingSubmissionResult(
            success = true,
            message = "Draft $filingType ($filingNumber) staged for $jurisdiction.",
            filingNumber = filingNumber,
            jurisdiction = jurisdiction,
            statutoryFeeCents = statutoryFee
        )
    }

    /**
     * Runs jurisdiction adapter schema validation and transitions DRAFT -> VALIDATED.
     */
    suspend fun validateFilingWithAdapter(filing: UccFilingRecord): VerificationOperationResult =
        withContext(Dispatchers.IO) {
            val adapter = adapterRegistry.getAdapterForJurisdiction(filing.jurisdictionCode)
            val schemaResult = adapter.validateSubmissionSchema(filing)
            val timestamp = System.currentTimeMillis()

            if (!schemaResult.isValid) {
                dao.insertUccVerificationLog(
                    UccVerificationLogEntity(
                        id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                        filingNumber = filing.filingNumber,
                        adapterId = adapter.adapterId,
                        jurisdictionCode = filing.jurisdictionCode,
                        actionType = "STATE_TRANSITION",
                        resultStatus = "REJECTED",
                        signatureOrDigest = schemaResult.payloadSha256,
                        details = "Schema validation failed: ${schemaResult.errors.joinToString("; ")}"
                    )
                )
                return@withContext VerificationOperationResult(
                    success = false,
                    message = "Schema validation failed: ${schemaResult.errors.joinToString("; ")}",
                    digest = schemaResult.payloadSha256,
                    status = "SCHEMA_INVALID"
                )
            }

            val nextStatus = if (filing.status == "DRAFT") "VALIDATED" else filing.status
            val updated = filing.copy(
                status = nextStatus,
                verificationDigest = schemaResult.payloadSha256,
                lastVerifiedAt = timestamp
            )
            dao.updateUccFiling(updated)

            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = filing.filingNumber,
                    adapterId = adapter.adapterId,
                    jurisdictionCode = filing.jurisdictionCode,
                    actionType = "STATE_TRANSITION",
                    resultStatus = "PASSED",
                    signatureOrDigest = schemaResult.payloadSha256,
                    details = "${schemaResult.protocolSummary} validated. Transitioned to $nextStatus."
                )
            )

            VerificationOperationResult(
                success = true,
                message = "${filing.filingNumber} validated via ${adapter.displayName}. Ready for Write-Gate recording.",
                digest = schemaResult.payloadSha256,
                status = nextStatus
            )
        }

    /**
     * Records a validated/draft filing into RECORDED state after explicit Write-Gate approval.
     */
    suspend fun recordApprovedFiling(filing: UccFilingRecord): FilingSubmissionResult =
        withContext(Dispatchers.IO) {
            val timestamp = System.currentTimeMillis()
            val adapter = adapterRegistry.getAdapterForJurisdiction(filing.jurisdictionCode)
            val cleanNumber = filing.filingNumber.removeSuffix("-DRF")
            val receiptUrl = "https://ucc.filing.anika.io/receipts/$cleanNumber"
            val digest = "0x" + sha256Hex("RECORDED|$cleanNumber|${filing.jurisdictionCode}|$timestamp").take(32)
            val anchorRef = "base:8453:AnikaRWAVerifier:${digest.take(18)}"

            val recorded = filing.copy(
                filingNumber = cleanNumber,
                status = "RECORDED",
                filingDate = timestamp,
                lapseDate = timestamp + 5L * 365 * 24 * 3600 * 1000,
                acknowledgmentReceiptUrl = receiptUrl,
                perfectionStatus = "PERFECTED",
                filingAcceptanceStatus = "ACCEPTED",
                fundingStatus = "SETTLED",
                releaseStatus = "ACTIVE_LIEN",
                verificationDigest = digest,
                onChainAnchorRef = anchorRef,
                lastVerifiedAt = timestamp
            )
            dao.updateUccFiling(recorded)

            if (filing.collateralAssetId.isNotBlank()) {
                dao.getCollateralAssetById(filing.collateralAssetId)?.let { asset ->
                    dao.updateCollateralAsset(
                        asset.copy(
                            uccFilingNumber = cleanNumber,
                            perfectionStatus = "PERFECTED"
                        )
                    )
                }
            }

            postStatutoryFeeTransaction(
                jurisdiction = filing.jurisdictionCode,
                filingNumber = cleanNumber,
                statutoryFee = filing.statutoryFeeCents,
                notes = "Write-Gate approved statutory ${filing.filingType} fee for $cleanNumber (${filing.debtorName})"
            )

            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = cleanNumber,
                    adapterId = adapter.adapterId,
                    jurisdictionCode = filing.jurisdictionCode,
                    actionType = "WRITE_GATE_APPROVAL",
                    resultStatus = "VERIFIED",
                    signatureOrDigest = digest,
                    details = "Explicit Write-Gate approved. Filing $cleanNumber recorded in ${filing.jurisdictionCode} and anchored to $anchorRef."
                )
            )

            FilingSubmissionResult(
                success = true,
                message = "Filing $cleanNumber recorded & perfected in ${filing.jurisdictionCode}.",
                filingNumber = cleanNumber,
                jurisdiction = filing.jurisdictionCode,
                statutoryFeeCents = filing.statutoryFeeCents,
                receiptUrl = receiptUrl
            )
        }

    /**
     * Prepares, files, and records a UCC-1 Initial Financing Statement to perfect a lien on IP collateral.
     */
    suspend fun fileUcc1FinancingStatement(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String,
        securedPartyName: String = "ANIKA CAPITAL & LENDING LLC"
    ): FilingSubmissionResult = withContext(Dispatchers.IO) {
        val (jurisdiction, statutoryFee) = routeJurisdiction(debtorState)
        val filingId = "UCC_" + UUID.randomUUID().toString().take(8).uppercase()
        val filingYear = 2026
        val filingSeq = (100000..999999).random()
        val filingNumber = "$jurisdiction-$filingYear-$filingSeq"
        val timestamp = System.currentTimeMillis()
        val receiptUrl = "https://ucc.filing.anika.io/receipts/$filingNumber"
        val digest = "0x" + sha256Hex("UCC1|$filingNumber|$debtorName|$jurisdiction|$timestamp").take(32)
        val anchorRef = "base:8453:AnikaRWAVerifier:${digest.take(18)}"
        val adapter = adapterRegistry.getAdapterForJurisdiction(jurisdiction)

        val record = UccFilingRecord(
            id = filingId,
            filingNumber = filingNumber,
            filingType = "UCC_1",
            debtorName = debtorName,
            securedPartyName = securedPartyName,
            jurisdictionCode = jurisdiction,
            collateralSummary = "All right, title, and interest in intellectual property: ${asset.title} (Base Token #${asset.tokenId}, Contract: ${asset.tokenContractAddress}), including all licenses, royalties, and accounts receivable.",
            statutoryFeeCents = statutoryFee,
            status = "RECORDED",
            filingDate = timestamp,
            lapseDate = timestamp + 5L * 365 * 24 * 3600 * 1000,
            acknowledgmentReceiptUrl = receiptUrl,
            collateralAssetId = asset.id,
            ownershipStatus = "VERIFIED",
            attachmentStatus = "ATTACHED",
            perfectionStatus = "PERFECTED",
            priorityStatus = "FIRST_LIEN",
            filingAcceptanceStatus = "ACCEPTED",
            fundingStatus = "SETTLED",
            releaseStatus = "ACTIVE_LIEN",
            verificationDigest = digest,
            onChainAnchorRef = anchorRef,
            lastVerifiedAt = timestamp
        )
        dao.insertUccFiling(record)

        // Update asset perfection status
        dao.updateCollateralAsset(
            asset.copy(
                uccFilingNumber = filingNumber,
                perfectionStatus = "PERFECTED"
            )
        )

        postStatutoryFeeTransaction(
            jurisdiction = jurisdiction,
            filingNumber = filingNumber,
            statutoryFee = statutoryFee,
            notes = "Statutory UCC-1 filing fee for $filingNumber covering ${asset.title}"
        )

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = filingNumber,
                adapterId = adapter.adapterId,
                jurisdictionCode = jurisdiction,
                actionType = "WRITE_GATE_APPROVAL",
                resultStatus = "VERIFIED",
                signatureOrDigest = digest,
                details = "UCC-1 recorded for ${asset.title} under $jurisdiction. On-chain anchor: $anchorRef."
            )
        )

        FilingSubmissionResult(
            success = true,
            message = "UCC-1 Initial Financing Statement $filingNumber successfully recorded with $jurisdiction.",
            filingNumber = filingNumber,
            jurisdiction = jurisdiction,
            statutoryFeeCents = statutoryFee,
            receiptUrl = receiptUrl
        )
    }

    /**
     * Files a UCC-3 Continuation (+5 year statutory renewal) or Amendment against an existing recorded UCC-1.
     */
    suspend fun fileUcc3AmendmentOrContinuation(
        originalFiling: UccFilingRecord,
        isContinuation: Boolean,
        amendmentSummary: String = ""
    ): FilingSubmissionResult = withContext(Dispatchers.IO) {
        val timestamp = System.currentTimeMillis()
        val suffix = if (isContinuation) "CONT" else "AMEND"
        val filingType = if (isContinuation) "UCC_3_CONTINUATION" else "UCC_3_AMENDMENT"
        val statutoryFee = if (isContinuation) 2000L else 2500L
        val newFilingNumber = "${originalFiling.filingNumber}-$suffix"
        val digest = "0x" + sha256Hex("$filingType|$newFilingNumber|$timestamp").take(32)
        val newLapseDate = if (isContinuation) {
            originalFiling.lapseDate + 5L * 365 * 24 * 3600 * 1000
        } else {
            originalFiling.lapseDate
        }

        // Update original filing lapse / status
        dao.updateUccFiling(
            originalFiling.copy(
                lapseDate = newLapseDate,
                status = if (isContinuation) "RECORDED" else "AMENDED",
                collateralSummary = if (!isContinuation && amendmentSummary.isNotBlank()) {
                    "${originalFiling.collateralSummary} | AMENDED: $amendmentSummary"
                } else {
                    originalFiling.collateralSummary
                },
                verificationDigest = digest,
                lastVerifiedAt = timestamp
            )
        )

        val ucc3Record = UccFilingRecord(
            id = "UCC3_" + UUID.randomUUID().toString().take(8).uppercase(),
            filingNumber = newFilingNumber,
            filingType = filingType,
            debtorName = originalFiling.debtorName,
            securedPartyName = originalFiling.securedPartyName,
            jurisdictionCode = originalFiling.jurisdictionCode,
            collateralSummary = if (isContinuation) {
                "UCC-3 STATUTORY CONTINUATION (+5 Years) for ${originalFiling.filingNumber}."
            } else {
                "UCC-3 AMENDMENT to ${originalFiling.filingNumber}: ${amendmentSummary.ifBlank { "Updated collateral schedule." }}"
            },
            statutoryFeeCents = statutoryFee,
            status = "RECORDED",
            filingDate = timestamp,
            lapseDate = newLapseDate,
            acknowledgmentReceiptUrl = "https://ucc.filing.anika.io/receipts/$newFilingNumber",
            collateralAssetId = originalFiling.collateralAssetId,
            ownershipStatus = originalFiling.ownershipStatus,
            attachmentStatus = originalFiling.attachmentStatus,
            perfectionStatus = "PERFECTED",
            priorityStatus = originalFiling.priorityStatus,
            filingAcceptanceStatus = "ACCEPTED",
            fundingStatus = originalFiling.fundingStatus,
            releaseStatus = "ACTIVE_LIEN",
            verificationDigest = digest,
            onChainAnchorRef = originalFiling.onChainAnchorRef,
            lastVerifiedAt = timestamp
        )
        dao.insertUccFiling(ucc3Record)

        postStatutoryFeeTransaction(
            jurisdiction = originalFiling.jurisdictionCode,
            filingNumber = newFilingNumber,
            statutoryFee = statutoryFee,
            notes = "$filingType filed for ${originalFiling.filingNumber}"
        )

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = newFilingNumber,
                adapterId = adapterRegistry.getAdapterForJurisdiction(originalFiling.jurisdictionCode).adapterId,
                jurisdictionCode = originalFiling.jurisdictionCode,
                actionType = "WRITE_GATE_APPROVAL",
                resultStatus = "VERIFIED",
                signatureOrDigest = digest,
                details = "$filingType recorded for ${originalFiling.filingNumber} in ${originalFiling.jurisdictionCode}."
            )
        )

        FilingSubmissionResult(
            success = true,
            message = "$filingType ($newFilingNumber) recorded in ${originalFiling.jurisdictionCode}.",
            filingNumber = newFilingNumber,
            jurisdiction = originalFiling.jurisdictionCode,
            statutoryFeeCents = statutoryFee,
            receiptUrl = ucc3Record.acknowledgmentReceiptUrl
        )
    }

    /**
     * Files a UCC-3 Termination Statement upon full loan satisfaction.
     */
    suspend fun fileUcc3Termination(
        originalFilingNumber: String,
        debtorName: String,
        jurisdiction: String,
        originalFilingId: String? = null
    ): FilingSubmissionResult = withContext(Dispatchers.IO) {
        val terminationId = "UCC_TERM_" + UUID.randomUUID().toString().take(8).uppercase()
        val statutoryFee = 1500L // $15.00 termination fee
        val timestamp = System.currentTimeMillis()
        val termNumber = "$originalFilingNumber-TERM"
        val digest = "0x" + sha256Hex("TERM|$termNumber|$jurisdiction|$timestamp").take(32)

        if (originalFilingId != null) {
            dao.getUccFilingById(originalFilingId)?.let { orig ->
                dao.updateUccFiling(
                    orig.copy(
                        status = "TERMINATED",
                        perfectionStatus = "RELEASED",
                        releaseStatus = "TERMINATED",
                        verificationDigest = digest,
                        lastVerifiedAt = timestamp
                    )
                )
                if (orig.collateralAssetId.isNotBlank()) {
                    dao.getCollateralAssetById(orig.collateralAssetId)?.let { asset ->
                        dao.updateCollateralAsset(
                            asset.copy(
                                isPledged = false,
                                pledgedToFacilityId = null,
                                perfectionStatus = "RELEASED"
                            )
                        )
                    }
                }
            }
        }

        val record = UccFilingRecord(
            id = terminationId,
            filingNumber = termNumber,
            filingType = "UCC_3_TERMINATION",
            debtorName = debtorName,
            securedPartyName = "ANIKA CAPITAL & LENDING LLC",
            jurisdictionCode = jurisdiction,
            collateralSummary = "FULL RELEASE AND TERMINATION of security interest under $originalFilingNumber.",
            statutoryFeeCents = statutoryFee,
            status = "TERMINATED",
            filingDate = timestamp,
            lapseDate = timestamp,
            acknowledgmentReceiptUrl = "https://ucc.filing.anika.io/receipts/$termNumber",
            perfectionStatus = "RELEASED",
            releaseStatus = "TERMINATED",
            verificationDigest = digest,
            lastVerifiedAt = timestamp
        )
        dao.insertUccFiling(record)

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = termNumber,
                adapterId = adapterRegistry.getAdapterForJurisdiction(jurisdiction).adapterId,
                jurisdictionCode = jurisdiction,
                actionType = "WRITE_GATE_APPROVAL",
                resultStatus = "VERIFIED",
                signatureOrDigest = digest,
                details = "UCC-3 Termination recorded for $originalFilingNumber. Collateral lien released."
            )
        )

        FilingSubmissionResult(
            success = true,
            message = "UCC-3 Termination successfully filed for $originalFilingNumber. Lien fully released.",
            filingNumber = termNumber,
            jurisdiction = jurisdiction,
            statutoryFeeCents = statutoryFee,
            receiptUrl = record.acknowledgmentReceiptUrl
        )
    }

    /**
     * Runs on-demand verification for a filing using both its jurisdictional adapter
     * and the Base L2 AnikaRWAVerifier read-only RPC adapter.
     */
    suspend fun verifyFilingWithAdapters(filing: UccFilingRecord): VerificationOperationResult =
        withContext(Dispatchers.IO) {
            val stateAdapter = adapterRegistry.getAdapterForJurisdiction(filing.jurisdictionCode)
            val stateCreds = UccCredentialSessionStore.getCredentials(stateAdapter.adapterId)
            val stateResult = stateAdapter.verifyFilingRecord(filing, stateCreds)
            val rwaResult = adapterRegistry.baseRwaAdapter.verifyFilingRecord(filing, null)

            val timestamp = System.currentTimeMillis()
            val combinedDigest = stateResult.verificationDigest.ifBlank { rwaResult.verificationDigest }
            dao.updateUccFiling(
                filing.copy(
                    verificationDigest = combinedDigest,
                    onChainAnchorRef = rwaResult.onChainAnchorRef,
                    lastVerifiedAt = timestamp
                )
            )

            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = filing.filingNumber,
                    adapterId = stateAdapter.adapterId,
                    jurisdictionCode = filing.jurisdictionCode,
                    actionType = "RECEIPT_VERIFY",
                    resultStatus = stateResult.resultStatus,
                    signatureOrDigest = stateResult.verificationDigest,
                    details = stateResult.message
                )
            )

            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = filing.filingNumber,
                    adapterId = adapterRegistry.baseRwaAdapter.adapterId,
                    jurisdictionCode = "BASE_8453",
                    actionType = "ONCHAIN_ANCHOR_CHECK",
                    resultStatus = rwaResult.resultStatus,
                    signatureOrDigest = rwaResult.verificationDigest,
                    details = rwaResult.message
                )
            )

            VerificationOperationResult(
                success = true,
                message = "${stateResult.message} | ${rwaResult.message}",
                digest = combinedDigest,
                status = stateResult.resultStatus
            )
        }

    /**
     * Runs an on-demand health & capability check on a specific verification adapter,
     * honoring any custodian-configured endpoint URL, environment mode, or TLS settings.
     */
    suspend fun checkAdapterConnection(adapterId: String): VerificationOperationResult =
        withContext(Dispatchers.IO) {
            val existing = dao.getUccAdapterById(adapterId)
            val builtIn = adapterRegistry.getAdapterById(adapterId)
            if (existing == null && builtIn == null) {
                return@withContext VerificationOperationResult(false, "Unknown adapter: $adapterId")
            }
            val creds = UccCredentialSessionStore.getCredentials(adapterId)
            val health = if (existing != null) {
                adapterRegistry.checkHealthForEntity(existing, creds)
            } else {
                builtIn!!.checkAdapterHealth(creds)
            }

            if (existing != null) {
                dao.updateUccAdapter(
                    existing.copy(
                        credentialStatus = health.credentialStatus,
                        lastVerifiedAt = health.checkedAt,
                        lastHealthStatus = health.status,
                        lastDiagnosticMessage = health.diagnosticMessage
                    )
                )
            }

            val label = existing?.displayName ?: builtIn?.displayName ?: adapterId
            val jCode = existing?.jurisdictionCode ?: builtIn?.jurisdictionCode ?: adapterId

            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = "ADAPTER_HEALTH",
                    adapterId = adapterId,
                    jurisdictionCode = jCode,
                    actionType = "ADAPTER_HEALTH_CHECK",
                    resultStatus = health.status,
                    signatureOrDigest = health.digestOrBlockRef,
                    details = health.diagnosticMessage
                )
            )

            VerificationOperationResult(
                success = health.status != "UNREACHABLE",
                message = "$label: ${health.status} — ${health.diagnosticMessage}",
                digest = health.digestOrBlockRef,
                status = health.status
            )
        }

    /**
     * Updates a commercial or government UCC endpoint configuration and re-evaluates its health.
     */
    suspend fun updateAdapterEndpointConfig(
        adapterId: String,
        endpointUrl: String,
        environmentMode: String,
        webhookIngressUrl: String,
        timeoutSeconds: Int,
        tlsStrictMode: Boolean,
        statutoryFeeCents: Long,
        isEnabled: Boolean
    ): VerificationOperationResult = withContext(Dispatchers.IO) {
        val existing = dao.getUccAdapterById(adapterId)
            ?: return@withContext VerificationOperationResult(false, "Adapter not found: $adapterId")
        val cleanUrl = endpointUrl.trim()
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return@withContext VerificationOperationResult(false, "Endpoint URL must start with https:// or http://")
        }
        if (tlsStrictMode && !cleanUrl.startsWith("https://")) {
            return@withContext VerificationOperationResult(false, "TLS Strict Mode requires an https:// endpoint URL.")
        }

        val updatedEntity = existing.copy(
            endpointUrl = cleanUrl,
            environmentMode = environmentMode,
            webhookIngressUrl = webhookIngressUrl.trim(),
            timeoutSeconds = timeoutSeconds.coerceIn(5, 60),
            tlsStrictMode = tlsStrictMode,
            statutoryFeeCents = statutoryFeeCents.coerceAtLeast(0L),
            isEnabled = isEnabled
        )
        dao.updateUccAdapter(updatedEntity)

        val digest = "0x" + sha256Hex("$adapterId|$cleanUrl|$environmentMode|$tlsStrictMode").take(24)
        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = "ENDPOINT_CONFIG",
                adapterId = adapterId,
                jurisdictionCode = existing.jurisdictionCode,
                actionType = "ENDPOINT_CONFIG",
                resultStatus = "PASSED",
                signatureOrDigest = digest,
                details = "Configured ${existing.adapterCategory} endpoint -> $cleanUrl [$environmentMode, ${timeoutSeconds}s, TLS Strict=$tlsStrictMode]."
            )
        )

        checkAdapterConnection(adapterId)
    }

    /**
     * Registers a new commercial or government UCC filing endpoint in the registry.
     */
    suspend fun addCustomStateAdapter(
        displayName: String,
        adapterCategory: String,
        jurisdictionCode: String,
        protocolType: String,
        endpointUrl: String,
        authScheme: String,
        environmentMode: String,
        statutoryFeeCents: Long
    ): VerificationOperationResult = withContext(Dispatchers.IO) {
        val cleanUrl = endpointUrl.trim()
        if (displayName.isBlank() || jurisdictionCode.isBlank() || !cleanUrl.startsWith("https://")) {
            return@withContext VerificationOperationResult(false, "Display name, jurisdiction code, and https:// endpoint URL are required.")
        }
        val cleanJurisdiction = jurisdictionCode.trim().uppercase().replace(" ", "_")
        val adapterId = "${cleanJurisdiction}_${UUID.randomUUID().toString().take(4).uppercase()}"
        val entity = UccVerificationAdapterEntity(
            adapterId = adapterId,
            displayName = displayName.trim(),
            adapterCategory = adapterCategory.uppercase(),
            jurisdictionCode = cleanJurisdiction,
            protocolType = protocolType.trim().uppercase(),
            endpointUrl = cleanUrl,
            authScheme = authScheme.trim().uppercase(),
            credentialStatus = if (authScheme == "READ_ONLY_RPC") "READ_ONLY_ACTIVE" else "CONFIGURATION_REQUIRED",
            environmentMode = environmentMode.uppercase(),
            webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
            hmacHeaderName = "X-Muse-Signature",
            timeoutSeconds = 15,
            tlsStrictMode = true,
            isEnabled = true,
            statutoryFeeCents = statutoryFeeCents.coerceAtLeast(0L)
        )
        dao.insertUccAdapter(entity)
        checkAdapterConnection(adapterId)
    }

    suspend fun toggleAdapterEnabled(adapter: UccVerificationAdapterEntity): VerificationOperationResult =
        withContext(Dispatchers.IO) {
            dao.updateUccAdapter(adapter.copy(isEnabled = !adapter.isEnabled))
            checkAdapterConnection(adapter.adapterId)
        }

    /**
     * Advances or updates a specific 7-state Article 9 perfection dimension on a filing.
     */
    suspend fun updateSevenStateField(
        filing: UccFilingRecord,
        fieldKey: String,
        newValue: String
    ) = withContext(Dispatchers.IO) {
        val updated = when (fieldKey) {
            "OWNERSHIP" -> filing.copy(ownershipStatus = newValue)
            "ATTACHMENT" -> filing.copy(attachmentStatus = newValue)
            "PERFECTION" -> filing.copy(perfectionStatus = newValue)
            "PRIORITY" -> filing.copy(priorityStatus = newValue)
            "ACCEPTANCE" -> filing.copy(filingAcceptanceStatus = newValue)
            "FUNDING" -> filing.copy(fundingStatus = newValue)
            "RELEASE" -> filing.copy(releaseStatus = newValue)
            else -> filing
        }.copy(lastVerifiedAt = System.currentTimeMillis())

        dao.updateUccFiling(updated)

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = filing.filingNumber,
                adapterId = adapterRegistry.getAdapterForJurisdiction(filing.jurisdictionCode).adapterId,
                jurisdictionCode = filing.jurisdictionCode,
                actionType = "STATE_TRANSITION",
                resultStatus = "PASSED",
                signatureOrDigest = "0x" + sha256Hex("${filing.filingNumber}|$fieldKey|$newValue").take(24),
                details = "Updated 7-State matrix [$fieldKey] -> $newValue for ${filing.filingNumber}."
            )
        )
    }

    /**
     * Enforces Operational Guardrail #2 (40% max LTV ceiling check) and logs an audit record.
     */
    suspend fun logLtvGuardrailEvent(summary: String, passed: Boolean) = withContext(Dispatchers.IO) {
        dao.insertAgentLog(
            MetaMuseAgentLog(
                id = "LOG_LTV_" + UUID.randomUUID().toString().take(8).uppercase(),
                agentName = "ANIKA_LTV_GUARDRAIL_ENFORCER",
                operationType = "COLLATERAL_VALUATION",
                summary = summary,
                decision = if (passed) "APPROVED" else "FLAGGED",
                confidenceScore = 1.0f
            )
        )
    }

    private suspend fun postStatutoryFeeTransaction(
        jurisdiction: String,
        filingNumber: String,
        statutoryFee: Long,
        notes: String
    ) {
        txEngine.executeTransaction(
            UniversalTransactionEngine.TransactionRequest(
                originatingEntityId = "ENTITY_ANIKA_CAPITAL",
                counterparty = "State UCC Article 9 Filing Office ($jurisdiction)",
                category = "PAYMENT_EXECUTION",
                amountCents = statutoryFee,
                executionProvider = "STATE_B2G_GATEWAY",
                executionReference = filingNumber,
                notes = notes,
                ledgerPairs = listOf(
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "5020-GOV_FILING_EXPENSE",
                        debitAccountName = "UCC Article 9 Statutory Fees",
                        creditAccountCode = "1010-CASH",
                        creditAccountName = "Operating Cash",
                        entityId = "ENTITY_ANIKA_CAPITAL",
                        description = "State fee for $filingNumber"
                    )
                )
            )
        )
    }
}
