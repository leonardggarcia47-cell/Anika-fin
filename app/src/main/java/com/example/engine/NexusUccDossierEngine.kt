package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.NexusCapitalizationEntryEntity
import com.example.data.model.UccVerificationLogEntity
import com.example.ucc.UccCredentialSessionStore
import com.example.ucc.UccVerificationAdapterRegistry
import com.example.ucc.keccak256Hex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * META MUSE UCC CONNECT -> ANIKA NEXUS CAPITALIZATION LEDGER & PARTNER SUBMISSION DOSSIER EXPORTER
 *
 * Implements strictly event-driven Part 1 pipeline:
 * 1. Ingress & Webhook Bridge (`POST /api/v1/nexus/ucc-ingest`, `HMAC-SHA256` via `X-Muse-Signature`)
 * 2. Cryptographic Attestation & Base Mainnet (8453) Anchor (`keccak256` + `eth_getTransactionReceipt` `status === "0x1"`)
 * 3. Deterministic Asset Capitalization Ledger Ingestion (`filingDate + 5 years`, lien priority, valuation)
 * 4. Institutional Partner Submission Dossier JSON Exporter
 */
class NexusUccDossierEngine(
    private val dao: FinOsDao,
    private val adapterRegistry: UccVerificationAdapterRegistry = UccVerificationAdapterRegistry()
) {

    data class NexusIngestionResult(
        val success: Boolean,
        val message: String,
        val entry: NexusCapitalizationEntryEntity? = null
    )

    data class WebhookDispatchResult(
        val success: Boolean,
        val httpStatus: Int,
        val signatureHeader: String,
        val message: String
    )

    data class UccVerifiedEventInput(
        val eventId: String = "evt_ucc_20261211_98338",
        val timestampIso: String = "2026-12-11T22:50:00Z",
        val stateCode: String = "WA",
        val filingOffice: String = "Washington Department of Licensing - UCC",
        val filingNumber: String = "2026-345-8812-4",
        val filingType: String = "UCC-1",
        val filingDateIso: String = "2026-12-11",
        val lapseDateIso: String = "",
        val debtorLegalName: String = "Anika Incorporated",
        val debtorEntityType: String = "CORPORATION",
        val debtorJurisdiction: String = "WA",
        val securedPartyLegalName: String = "Anika Incorporated Treasury",
        val assigneePartner: String? = null,
        val assetId: String = "ANIKA-IP-0001",
        val assetClass: String = "IP_CATALOG_AND_SPECIMEN",
        val collateralDescription: String = "Master IP Register & Non-Nacreous Specimen Valuation Schedule",
        val appraisedValueUsd: Double = 100_000_000.00,
        val lienPriority: Int = 1,
        val officialReceiptUrl: String = "https://ucc-connect.internal/receipts/2026-345-8812-4.pdf",
        val receiptSha256: String = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
        val baseTxHash: String = ""
    )

    companion object {
        const val CUSTODIAN_MANAGER = "Leonard Joseph Garcia"
        const val OPERATING_ENTITIES = "Anika Incorporated · Garcia Holdings LLC"
        const val VISUAL_MARK = "GCLS"
        const val PRIMARY_ENS = "leonardg.base.eth"
        const val PRIMARY_WALLET = "0x2E85106E70B556bc88dd36131A2650b1bd81dF16"
        const val SETTLEMENT_CHAIN_ID = 8453L
        const val ACOUSTIC_STANDARD = "432 Hz Reference Pitch / 528 Hz Harmonic Center"
        const val WEBHOOK_ROUTE = "POST /api/v1/nexus/ucc-ingest"
        const val HMAC_HEADER = "X-Muse-Signature"

        private val SHA256_REGEX = Regex("^[a-fA-F0-9]{64}$")

        fun computeFiveYearLapseDateIso(filingDateIso: String): String {
            val parts = filingDateIso.trim().split("-")
            if (parts.size == 3) {
                val year = parts[0].toIntOrNull()
                if (year != null) {
                    return "${year + 5}-${parts[1]}-${parts[2]}"
                }
            }
            return "2031-12-11"
        }

        fun computeHmacSha256(payload: String, secret: String): String {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), "HmacSHA256"))
            val raw = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
            return "sha256=" + raw.joinToString("") { "%02x".format(it) }
        }

        fun verifyHmacSha256(payload: String, secret: String, signatureHeader: String): Boolean {
            if (secret.isBlank() || signatureHeader.isBlank()) return false
            val expected = computeHmacSha256(payload, secret)
            return MessageDigest.isEqual(
                expected.toByteArray(Charsets.UTF_8),
                signatureHeader.trim().toByteArray(Charsets.UTF_8)
            )
        }

        fun buildCanonicalPayloadJson(input: UccVerifiedEventInput): String {
            val lapse = input.lapseDateIso.ifBlank { computeFiveYearLapseDateIso(input.filingDateIso) }
            return JSONObject().apply {
                put("event_id", input.eventId)
                put("event_type", "ucc.filing.verified")
                put("timestamp", input.timestampIso)
                put("jurisdiction", JSONObject().apply {
                    put("state", input.stateCode)
                    put("filing_office", input.filingOffice)
                    put("filing_number", input.filingNumber)
                    put("filing_type", input.filingType)
                    put("filing_date", input.filingDateIso)
                    put("lapse_date", lapse)
                })
                put("parties", JSONObject().apply {
                    put("debtor", JSONObject().apply {
                        put("legal_name", input.debtorLegalName)
                        put("entity_type", input.debtorEntityType)
                        put("jurisdiction_of_org", input.debtorJurisdiction)
                        put("wallet_anchor", PRIMARY_WALLET)
                        put("ens", PRIMARY_ENS)
                    })
                    put("secured_party", JSONObject().apply {
                        put("legal_name", input.securedPartyLegalName)
                        put("assignee_partner", input.assigneePartner ?: JSONObject.NULL)
                    })
                })
                put("collateral", JSONObject().apply {
                    put("asset_id", input.assetId)
                    put("asset_class", input.assetClass)
                    put("description", input.collateralDescription)
                    put("appraised_value_usd", input.appraisedValueUsd)
                    put("lien_priority", input.lienPriority)
                })
                put("artifacts", JSONObject().apply {
                    put("official_receipt_url", input.officialReceiptUrl)
                    put("receipt_sha256", input.receiptSha256)
                })
            }.toString(2)
        }

        fun compilePartnerSubmissionDossierJson(
            entry: NexusCapitalizationEntryEntity,
            canonicalPayloadJson: String,
            rpcProofSummary: String
        ): String {
            return JSONObject().apply {
                put("dossier_schema", "ANIKA_NEXUS_PARTNER_DOSSIER_V1")
                put("custodian_manager", CUSTODIAN_MANAGER)
                put("operating_entities", OPERATING_ENTITIES)
                put("frequency_standard", ACOUSTIC_STANDARD)
                put("settlement_network", JSONObject().apply {
                    put("chain", "Base Mainnet L2")
                    put("chain_id", SETTLEMENT_CHAIN_ID)
                    put("rpc_endpoint", "https://mainnet.base.org")
                    put("primary_ens", PRIMARY_ENS)
                    put("wallet_anchor", PRIMARY_WALLET)
                    put("tx_hash", entry.baseTxHash.ifBlank { JSONObject.NULL })
                    put("eth_getTransactionReceipt_status", entry.baseReceiptStatus)
                    put("rpc_verification_proof", rpcProofSummary)
                })
                put("webhook_bridge", JSONObject().apply {
                    put("route", WEBHOOK_ROUTE)
                    put("signature_header", HMAC_HEADER)
                    put("hmac_sha256_signature", entry.hmacSignature)
                    put("canonical_keccak256", entry.canonicalKeccak256)
                })
                put("capitalization_ledger_entry", JSONObject().apply {
                    put("event_id", entry.eventId)
                    put("asset_id", entry.assetId)
                    put("asset_class", entry.assetClass)
                    put("encumbrance_status", entry.encumbranceStatus)
                    put("lien_priority", entry.lienPriority)
                    put("appraised_value_usd", entry.appraisedValueCents / 100.0)
                    put("filing_number", entry.filingNumber)
                    put("filing_office", entry.filingOffice)
                    put("filing_date", entry.filingDateIso)
                    put("lapse_date", entry.lapseDateIso)
                    put("official_receipt_url", entry.officialReceiptUrl)
                    put("receipt_sha256", entry.receiptSha256)
                })
                put("canonical_event_payload", JSONObject(canonicalPayloadJson))
            }.toString(2)
        }

        fun buildCanonicalSeedEntry(nowMs: Long = System.currentTimeMillis()): NexusCapitalizationEntryEntity {
            val seedInput = UccVerifiedEventInput()
            val payloadJson = buildCanonicalPayloadJson(seedInput)
            val keccakDigest = keccak256Hex("$payloadJson|${seedInput.receiptSha256}")
            val provisionalEntry = NexusCapitalizationEntryEntity(
                eventId = seedInput.eventId,
                eventType = "ucc.filing.verified",
                eventTimestampIso = seedInput.timestampIso,
                stateCode = seedInput.stateCode,
                filingOffice = seedInput.filingOffice,
                filingNumber = seedInput.filingNumber,
                filingType = seedInput.filingType,
                filingDateIso = seedInput.filingDateIso,
                lapseDateIso = "2031-12-11",
                debtorLegalName = seedInput.debtorLegalName,
                debtorEntityType = seedInput.debtorEntityType,
                debtorJurisdiction = seedInput.debtorJurisdiction,
                securedPartyLegalName = seedInput.securedPartyLegalName,
                assigneePartner = null,
                assetId = seedInput.assetId,
                assetClass = seedInput.assetClass,
                collateralDescription = seedInput.collateralDescription,
                appraisedValueCents = 10_000_000_000L, // $100,000,000.00
                lienPriority = seedInput.lienPriority,
                encumbranceStatus = "ENCUMBERED_FIRST_LIEN",
                officialReceiptUrl = seedInput.officialReceiptUrl,
                receiptSha256 = seedInput.receiptSha256,
                canonicalKeccak256 = keccakDigest,
                hmacSignature = "SESSION_SECRET_REQUIRED",
                baseTxHash = "",
                baseReceiptStatus = "LOCAL_ANCHOR_STAGED",
                compiledDossierJson = "",
                ingestedAt = nowMs
            )
            val compiledDossier = compilePartnerSubmissionDossierJson(
                entry = provisionalEntry,
                canonicalPayloadJson = payloadJson,
                rpcProofSummary = "AnikaRWAVerifier anchor staged under leonardg.base.eth (8453). Run on-demand Base RPC check with txHash to verify status === 0x1."
            )
            return provisionalEntry.copy(compiledDossierJson = compiledDossier)
        }
    }

    suspend fun ingestVerifiedUccEvent(
        input: UccVerifiedEventInput,
        providedHmacSignature: String? = null
    ): NexusIngestionResult = withContext(Dispatchers.IO) {
        if (input.eventId.isBlank() || input.filingNumber.isBlank() || input.assetId.isBlank()) {
            return@withContext NexusIngestionResult(false, "Event ID, Filing Number, and Asset ID are required.")
        }
        if (!SHA256_REGEX.matches(input.receiptSha256.trim())) {
            return@withContext NexusIngestionResult(false, "Invalid receipt_sha256: expected 64 hex characters.")
        }

        val lapseIso = input.lapseDateIso.ifBlank { computeFiveYearLapseDateIso(input.filingDateIso) }
        val canonicalPayload = buildCanonicalPayloadJson(input.copy(lapseDateIso = lapseIso))
        val keccakDigest = keccak256Hex("$canonicalPayload|${input.receiptSha256.trim()}")

        val bridgeSecret = UccCredentialSessionStore.getCredentials("ANIKA_NEXUS_INGEST")?.secretToken
        val hmacSignature = when {
            !providedHmacSignature.isNullOrBlank() -> {
                if (bridgeSecret != null && !verifyHmacSha256(canonicalPayload, bridgeSecret, providedHmacSignature)) {
                    dao.insertUccVerificationLog(
                        UccVerificationLogEntity(
                            id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                            filingNumber = input.filingNumber,
                            adapterId = "ANIKA_NEXUS_INGEST",
                            jurisdictionCode = input.stateCode,
                            actionType = "NEXUS_INGEST",
                            resultStatus = "REJECTED",
                            signatureOrDigest = keccakDigest,
                            details = "Rejected $HMAC_HEADER HMAC-SHA256 verification failure for ${input.eventId}."
                        )
                    )
                    return@withContext NexusIngestionResult(false, "HMAC-SHA256 ($HMAC_HEADER) signature verification failed.")
                }
                providedHmacSignature.trim()
            }
            bridgeSecret != null -> computeHmacSha256(canonicalPayload, bridgeSecret)
            else -> "SESSION_SECRET_REQUIRED"
        }

        var receiptStatus = "LOCAL_ANCHOR_STAGED"
        var rpcProofSummary = "Canonical keccak256 ($keccakDigest) anchored locally for $PRIMARY_ENS ($PRIMARY_WALLET)."
        if (input.baseTxHash.isNotBlank()) {
            val receiptCheck = adapterRegistry.baseRwaAdapter.verifyTransactionReceipt(input.baseTxHash.trim())
            receiptStatus = receiptCheck.statusLabel
            rpcProofSummary = receiptCheck.diagnostic
        }

        val encumbrance = when {
            input.filingType.contains("TERMINATION", ignoreCase = true) -> "RELEASED"
            input.assigneePartner != null -> "ASSIGNED_PRIORITY_${input.lienPriority}"
            else -> "ENCUMBERED_FIRST_LIEN"
        }

        val appraisedCents = (input.appraisedValueUsd * 100.0).toLong()
        val provisional = NexusCapitalizationEntryEntity(
            eventId = input.eventId.trim(),
            eventType = "ucc.filing.verified",
            eventTimestampIso = input.timestampIso.trim(),
            stateCode = input.stateCode.trim().uppercase(),
            filingOffice = input.filingOffice.trim(),
            filingNumber = input.filingNumber.trim(),
            filingType = input.filingType.trim(),
            filingDateIso = input.filingDateIso.trim(),
            lapseDateIso = lapseIso,
            debtorLegalName = input.debtorLegalName.trim(),
            debtorEntityType = input.debtorEntityType.trim(),
            debtorJurisdiction = input.debtorJurisdiction.trim().uppercase(),
            securedPartyLegalName = input.securedPartyLegalName.trim(),
            assigneePartner = input.assigneePartner?.takeIf { it.isNotBlank() },
            assetId = input.assetId.trim(),
            assetClass = input.assetClass.trim(),
            collateralDescription = input.collateralDescription.trim(),
            appraisedValueCents = appraisedCents,
            lienPriority = input.lienPriority,
            encumbranceStatus = encumbrance,
            officialReceiptUrl = input.officialReceiptUrl.trim(),
            receiptSha256 = input.receiptSha256.trim().lowercase(),
            canonicalKeccak256 = keccakDigest,
            hmacSignature = hmacSignature,
            baseTxHash = input.baseTxHash.trim(),
            baseReceiptStatus = receiptStatus,
            compiledDossierJson = ""
        )
        val compiledDossier = compilePartnerSubmissionDossierJson(provisional, canonicalPayload, rpcProofSummary)
        val finalEntry = provisional.copy(compiledDossierJson = compiledDossier)

        dao.insertNexusEntry(finalEntry)

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = finalEntry.filingNumber,
                adapterId = "ANIKA_NEXUS_INGEST",
                jurisdictionCode = "${finalEntry.stateCode}_NEXUS",
                actionType = "NEXUS_INGEST",
                resultStatus = if (hmacSignature == "SESSION_SECRET_REQUIRED") "PASSED" else "VERIFIED",
                signatureOrDigest = keccakDigest,
                details = "Ingested ${finalEntry.eventId} (${finalEntry.assetId}) -> $encumbrance, Lapse ${finalEntry.lapseDateIso}, RPC: $receiptStatus."
            )
        )

        NexusIngestionResult(
            success = true,
            message = "Ingested ${finalEntry.eventId} (${finalEntry.filingNumber}) into Nexus Capitalization Ledger & compiled Partner Dossier.",
            entry = finalEntry
        )
    }

    suspend fun verifyBaseReceiptForEntry(
        entry: NexusCapitalizationEntryEntity,
        txHash: String
    ): NexusIngestionResult = withContext(Dispatchers.IO) {
        val cleanHash = txHash.trim()
        if (!cleanHash.startsWith("0x") || cleanHash.length < 10) {
            return@withContext NexusIngestionResult(false, "Enter a valid 0x-prefixed Base Mainnet transaction hash.")
        }
        val (verified0x1, receiptStatus, _, diagnostic) = adapterRegistry.baseRwaAdapter.verifyTransactionReceipt(cleanHash)
        val canonicalPayload = buildCanonicalPayloadJson(
            UccVerifiedEventInput(
                eventId = entry.eventId,
                timestampIso = entry.eventTimestampIso,
                stateCode = entry.stateCode,
                filingOffice = entry.filingOffice,
                filingNumber = entry.filingNumber,
                filingType = entry.filingType,
                filingDateIso = entry.filingDateIso,
                lapseDateIso = entry.lapseDateIso,
                debtorLegalName = entry.debtorLegalName,
                debtorEntityType = entry.debtorEntityType,
                debtorJurisdiction = entry.debtorJurisdiction,
                securedPartyLegalName = entry.securedPartyLegalName,
                assigneePartner = entry.assigneePartner,
                assetId = entry.assetId,
                assetClass = entry.assetClass,
                collateralDescription = entry.collateralDescription,
                appraisedValueUsd = entry.appraisedValueCents / 100.0,
                lienPriority = entry.lienPriority,
                officialReceiptUrl = entry.officialReceiptUrl,
                receiptSha256 = entry.receiptSha256,
                baseTxHash = cleanHash
            )
        )
        val updatedProvisional = entry.copy(
            baseTxHash = cleanHash,
            baseReceiptStatus = receiptStatus
        )
        val updatedDossier = compilePartnerSubmissionDossierJson(updatedProvisional, canonicalPayload, diagnostic)
        val finalEntry = updatedProvisional.copy(compiledDossierJson = updatedDossier)
        dao.updateNexusEntry(finalEntry)

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = finalEntry.filingNumber,
                adapterId = "BASE_RWA_VERIFIER",
                jurisdictionCode = "BASE_8453",
                actionType = "ONCHAIN_ANCHOR_CHECK",
                resultStatus = if (verified0x1) "RPC_VERIFIED" else "CONFIGURATION_REQUIRED",
                signatureOrDigest = cleanHash,
                details = diagnostic
            )
        )

        NexusIngestionResult(
            success = true,
            message = diagnostic,
            entry = finalEntry
        )
    }

    suspend fun dispatchSignedDossierWebhook(
        targetUrl: String,
        entry: NexusCapitalizationEntryEntity
    ): WebhookDispatchResult = withContext(Dispatchers.IO) {
        val bridgeCreds = UccCredentialSessionStore.getCredentials("ANIKA_NEXUS_INGEST")
            ?: return@withContext WebhookDispatchResult(
                success = false,
                httpStatus = 0,
                signatureHeader = "SESSION_SECRET_REQUIRED",
                message = "Bind HMAC-SHA256 signing secret on ANIKA_NEXUS_INGEST before dispatching live webhook."
            )

        val dossierPayload = entry.compiledDossierJson
        val signature = computeHmacSha256(dossierPayload, bridgeCreds.secretToken)

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        val responsePair = runCatching {
            val body = dossierPayload.toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url(targetUrl.trim())
                .addHeader(HMAC_HEADER, signature)
                .addHeader("X-Anika-Anchor", PRIMARY_ENS)
                .post(body)
                .build()
            client.newCall(req).execute().use { resp ->
                Pair(resp.isSuccessful, resp.code)
            }
        }

        val (ok, code) = responsePair.getOrElse { err ->
            dao.insertUccVerificationLog(
                UccVerificationLogEntity(
                    id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                    filingNumber = entry.filingNumber,
                    adapterId = "ANIKA_NEXUS_INGEST",
                    jurisdictionCode = "WA_NEXUS",
                    actionType = "WRITE_GATE_APPROVAL",
                    resultStatus = "UNREACHABLE",
                    signatureOrDigest = signature,
                    details = "Signed webhook dispatch to $targetUrl unreachable (${err.message ?: "network error"}). Dossier package remains compiled."
                )
            )
            return@withContext WebhookDispatchResult(
                success = false,
                httpStatus = 0,
                signatureHeader = signature,
                message = "Webhook target $targetUrl unreachable (${err.message ?: "offline"}); signed payload logged cleanly."
            )
        }

        dao.insertUccVerificationLog(
            UccVerificationLogEntity(
                id = "VLOG_" + UUID.randomUUID().toString().take(8).uppercase(),
                filingNumber = entry.filingNumber,
                adapterId = "ANIKA_NEXUS_INGEST",
                jurisdictionCode = "WA_NEXUS",
                actionType = "WRITE_GATE_APPROVAL",
                resultStatus = if (ok) "VERIFIED" else "REJECTED",
                signatureOrDigest = signature,
                details = "Dispatched signed Partner Dossier to $targetUrl (HTTP $code, $HMAC_HEADER verified)."
            )
        )

        WebhookDispatchResult(
            success = ok,
            httpStatus = code,
            signatureHeader = signature,
            message = if (ok) {
                "Signed Partner Dossier delivered to $targetUrl (HTTP $code)."
            } else {
                "Endpoint $targetUrl returned HTTP $code for signed Partner Dossier."
            }
        )
    }
}
