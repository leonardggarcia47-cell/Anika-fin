package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.CapitalFacility
import com.example.data.model.CapitalRepayment
import com.example.data.model.IpCollateralAsset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * ANIKA CAPITAL Engine
 *
 * Financing assessments, underwriting, disbursements, repayment schedules,
 * and collateral lien management.
 */
class CapitalFinancingEngine(
    private val dao: FinOsDao,
    private val txEngine: UniversalTransactionEngine
) {

    data class UnderwritingAssessment(
        val isEligible: Boolean,
        val maxAllowableCreditCents: Long,
        val currentValuationCents: Long,
        val ltvPercentage: Double,
        val recommendedRateBps: Int,
        val reason: String
    )

    data class OriginationResult(
        val success: Boolean,
        val message: String,
        val facilityId: String? = null,
        val disbursementTxId: String? = null
    )

    /**
     * Assesses IP collateral eligibility based on valuation, perfection status, and 35% LTV cap.
     */
    fun assessCollateral(asset: IpCollateralAsset): UnderwritingAssessment {
        if (asset.isPledged) {
            return UnderwritingAssessment(
                isEligible = false,
                maxAllowableCreditCents = 0L,
                currentValuationCents = asset.verifiedValuationCents,
                ltvPercentage = 0.0,
                recommendedRateBps = 0,
                reason = "Collateral asset is already pledged to facility ${asset.pledgedToFacilityId}."
            )
        }

        val valuation = asset.verifiedValuationCents
        if (valuation <= 0) {
            return UnderwritingAssessment(
                isEligible = false,
                maxAllowableCreditCents = 0L,
                currentValuationCents = 0L,
                ltvPercentage = 0.0,
                recommendedRateBps = 0,
                reason = "Asset has zero verified valuation."
            )
        }

        // Maximum 35% Loan-to-Value on verified intellectual property
        val maxCredit = (valuation * 0.35).toLong()
        val rateBps = if (asset.perfectionStatus == "PERFECTED") 650 else 850 // 6.50% vs 8.50%

        return UnderwritingAssessment(
            isEligible = true,
            maxAllowableCreditCents = maxCredit,
            currentValuationCents = valuation,
            ltvPercentage = 35.0,
            recommendedRateBps = rateBps,
            reason = "Eligible for IP-backed financing facility under UCC Article 9 guidelines."
        )
    }

    /**
     * Originates a capital facility, pledges the collateral, creates repayment installments,
     * and executes the disbursement transaction.
     */
    suspend fun originateAndDisburseFacility(
        asset: IpCollateralAsset,
        borrowerEntity: String,
        counterpartyName: String,
        principalCents: Long,
        termMonths: Int = 12
    ): OriginationResult = withContext(Dispatchers.IO) {
        val assessment = assessCollateral(asset)
        if (!assessment.isEligible) {
            return@withContext OriginationResult(false, assessment.reason)
        }
        val hardLtvCeilingCents = (asset.verifiedValuationCents * 0.40).toLong()
        if (principalCents > hardLtvCeilingCents) {
            val breachPct = if (asset.verifiedValuationCents > 0) (principalCents.toDouble() / asset.verifiedValuationCents) * 100.0 else 0.0
            val refusalMsg = "LTV GUARDRAIL BREACH: Requested draw ($${principalCents / 100.0}, ${"%.1f".format(breachPct)}% LTV) exceeds strict 40.0% maximum LTV ceiling for ${asset.title}."
            dao.insertAgentLog(
                com.example.data.model.MetaMuseAgentLog(
                    id = "LOG_LTV_" + UUID.randomUUID().toString().take(8).uppercase(),
                    agentName = "ANIKA_LTV_GUARDRAIL_ENFORCER",
                    operationType = "COLLATERAL_VALUATION",
                    summary = refusalMsg,
                    decision = "FLAGGED",
                    confidenceScore = 1.0f
                )
            )
            return@withContext OriginationResult(false, refusalMsg)
        }
        if (principalCents > assessment.maxAllowableCreditCents) {
            return@withContext OriginationResult(
                false,
                "Requested principal ($${principalCents / 100.0}) exceeds recommended 35% underwriting target ($${assessment.maxAllowableCreditCents / 100.0})."
            )
        }

        val facilityId = "FACILITY_" + UUID.randomUUID().toString().take(8).uppercase()
        val facilityNumber = "AK-FACILITY-2026-" + (100..999).random()
        val timestamp = System.currentTimeMillis()
        val maturityDate = timestamp + termMonths.toLong() * 30 * 24 * 3600 * 1000

        val facility = CapitalFacility(
            id = facilityId,
            facilityNumber = facilityNumber,
            borrowerEntity = borrowerEntity,
            counterpartyName = counterpartyName,
            facilityType = "IP_BACKED_CREDIT",
            principalCents = principalCents,
            interestRateBps = assessment.recommendedRateBps,
            disbursedCents = principalCents,
            repaidCents = 0L,
            outstandingCents = principalCents,
            maturityDate = maturityDate,
            collateralAssetId = asset.id,
            status = "ACTIVE"
        )
        dao.insertFacility(facility)

        // Lock collateral
        dao.updateCollateralAsset(
            asset.copy(
                isPledged = true,
                pledgedToFacilityId = facilityId,
                perfectionStatus = if (asset.uccFilingNumber != null) "PERFECTED" else "ATTACHED"
            )
        )

        // Create 4 quarterly repayment installments
        val installmentsCount = 4
        val principalPerInstallment = principalCents / installmentsCount
        val interestPerInstallment = (principalCents * (assessment.recommendedRateBps / 10000.0) / installmentsCount).toLong()
        val repayments = mutableListOf<CapitalRepayment>()

        for (i in 1..installmentsCount) {
            val due = timestamp + (i * 90L * 24 * 3600 * 1000)
            repayments.add(
                CapitalRepayment(
                    id = "REP_${facilityId}_$i",
                    facilityId = facilityId,
                    installmentNumber = i,
                    dueDate = due,
                    principalDueCents = principalPerInstallment,
                    interestDueCents = interestPerInstallment,
                    totalDueCents = principalPerInstallment + interestPerInstallment,
                    paidCents = 0L,
                    status = "UPCOMING"
                )
            )
        }
        dao.insertRepayments(repayments)

        // Execute capital disbursement transaction
        val txResult = txEngine.executeTransaction(
            UniversalTransactionEngine.TransactionRequest(
                originatingEntityId = "ENTITY_ANIKA_CAPITAL",
                counterparty = borrowerEntity,
                category = "CAPITAL_DISBURSEMENT",
                amountCents = principalCents,
                executionProvider = "ANIKA_CAPITAL_LENDING_RAIL",
                executionReference = facilityNumber,
                notes = "Disbursement for $facilityNumber secured by ${asset.title}",
                ledgerPairs = listOf(
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "1300-LOANS_RECEIVABLE",
                        debitAccountName = "Notes Receivable - $counterpartyName",
                        creditAccountCode = "1010-CASH",
                        creditAccountName = "Capital Lending Escrow",
                        entityId = "ENTITY_ANIKA_CAPITAL",
                        description = "Capital disbursement to $counterpartyName"
                    )
                )
            )
        )

        OriginationResult(
            success = true,
            message = "Facility $facilityNumber originated. Disbursed $${principalCents / 100.0} against ${asset.title}.",
            facilityId = facilityId,
            disbursementTxId = txResult.transactionId
        )
    }

    /**
     * Processes an installment repayment, credits principal and interest,
     * and releases collateral if facility is fully repaid.
     */
    suspend fun processRepayment(
        repayment: CapitalRepayment,
        facility: CapitalFacility
    ): Boolean = withContext(Dispatchers.IO) {
        val timestamp = System.currentTimeMillis()
        val updatedRepayment = repayment.copy(
            paidCents = repayment.totalDueCents,
            status = "PAID",
            paidAt = timestamp,
            paymentTxId = "TX_REP_${repayment.id}"
        )
        dao.updateRepayment(updatedRepayment)

        val newRepaid = facility.repaidCents + repayment.principalDueCents
        val newOutstanding = (facility.principalCents - newRepaid).coerceAtLeast(0L)
        val isPaidInFull = newOutstanding == 0L

        val updatedFacility = facility.copy(
            repaidCents = newRepaid,
            outstandingCents = newOutstanding,
            status = if (isPaidInFull) "PAID_IN_FULL" else "ACTIVE"
        )
        dao.updateFacility(updatedFacility)

        // Post accounting entries
        txEngine.executeTransaction(
            UniversalTransactionEngine.TransactionRequest(
                originatingEntityId = facility.borrowerEntity,
                counterparty = "ANIKA CAPITAL & LENDING LLC",
                category = "CAPITAL_REPAYMENT",
                amountCents = repayment.totalDueCents,
                executionReference = repayment.id,
                notes = "Repayment installment #${repayment.installmentNumber} for ${facility.facilityNumber}",
                ledgerPairs = listOf(
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "1010-CASH",
                        debitAccountName = "Cash - Lending Vault",
                        creditAccountCode = "1300-LOANS_RECEIVABLE",
                        creditAccountName = "Principal Reduction",
                        entityId = "ENTITY_ANIKA_CAPITAL",
                        description = "Principal repayment for ${facility.facilityNumber}"
                    ),
                    UniversalTransactionEngine.LedgerPair(
                        debitAccountCode = "1010-CASH",
                        debitAccountName = "Cash - Lending Vault",
                        creditAccountCode = "4020-INTEREST_INCOME",
                        creditAccountName = "Interest Revenue on IP Collateral",
                        entityId = "ENTITY_ANIKA_CAPITAL",
                        description = "Interest collected on installment #${repayment.installmentNumber}"
                    )
                )
            )
        )

        // If paid in full, release collateral
        if (isPaidInFull) {
            val asset = dao.getCollateralAssetById(facility.collateralAssetId)
            if (asset != null) {
                dao.updateCollateralAsset(
                    asset.copy(
                        isPledged = false,
                        pledgedToFacilityId = null,
                        perfectionStatus = "RELEASED"
                    )
                )
            }
        }

        true
    }
}
