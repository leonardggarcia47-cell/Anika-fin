package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FinOsDatabase
import com.example.data.model.BankingAccount
import com.example.data.model.BusinessEntity
import com.example.data.model.CapitalFacility
import com.example.data.model.CapitalRepayment
import com.example.data.model.CommerceCustomer
import com.example.data.model.CommerceInvoice
import com.example.data.model.CommerceSubscription
import com.example.data.model.GeneralLedgerEntry
import com.example.data.model.IpCollateralAsset
import com.example.data.model.MetaMuseAgentLog
import com.example.data.model.NexusCapitalizationEntryEntity
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccVerificationLogEntity
import com.example.data.model.UccWriteGateRequest
import com.example.data.model.UniversalTransaction
import com.example.data.repository.FinOsRepository
import com.example.engine.DoubleEntryAccountingEngine
import com.example.engine.MetaMuseOrchestrator
import com.example.engine.NexusUccDossierEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FinOsNavSection(val title: String, val badge: String = "") {
    DASHBOARD("Executive Terminal"),
    REAL_MARKET("Real Market & Tech"),
    BANKING("Banking & Treasury"),
    COMMERCE("Subscriptions & Billing"),
    CAPITAL("ANIKA CAPITAL"),
    BLOCKCHAIN("Base Blockchain & \$ANIKA"),
    COLLATERAL_UCC("IP Collateral Vault"),
    UCC_FILINGS("UCC Management"),
    STATE_ADAPTERS("State Adapters"),
    ACCOUNTING("Double-Entry Ledger"),
    META_MUSE("META MUSE AI Ops"),
    TRADING("Agentic Trading Desk"),
    TRANSACTIONS("Universal History")
}

class FinOsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = FinOsDatabase.getInstance(application)
    val repository = FinOsRepository(database.finOsDao())

    private val _currentSection = MutableStateFlow(FinOsNavSection.DASHBOARD)
    val currentSection: StateFlow<FinOsNavSection> = _currentSection.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _systemAuditReport = MutableStateFlow<MetaMuseOrchestrator.SystemDiagnosticReport?>(null)
    val systemAuditReport: StateFlow<MetaMuseOrchestrator.SystemDiagnosticReport?> = _systemAuditReport.asStateFlow()

    private val _founderMfaActive = MutableStateFlow(false)
    val founderMfaActive: StateFlow<Boolean> = _founderMfaActive.asStateFlow()

    private val aiEngine = com.example.engine.FirebaseAiLogicEngine()

    private val _aiInsightText = MutableStateFlow<String?>("META MUSE AI Assistant initialized. Tap below to analyze portfolio risk or generate real-time market insights.")
    val aiInsightText: StateFlow<String?> = _aiInsightText.asStateFlow()

    private val _vaultShardState = MutableStateFlow(repository.getVaultShardState())
    val vaultShardState: StateFlow<com.example.engine.FlipSecretVaultEngine.VaultShardState> = _vaultShardState.asStateFlow()

    private val _isDecoyMode = MutableStateFlow(repository.isDecoyMode())
    val isDecoyMode: StateFlow<Boolean> = _isDecoyMode.asStateFlow()

    private val _stealthAddressResult = MutableStateFlow<com.example.engine.FlipSecretVaultEngine.StealthAddressResult?>(null)
    val stealthAddressResult: StateFlow<com.example.engine.FlipSecretVaultEngine.StealthAddressResult?> = _stealthAddressResult.asStateFlow()

    private val _selectedBaseChainId = MutableStateFlow(8453L)
    val selectedBaseChainId: StateFlow<Long> = _selectedBaseChainId.asStateFlow()

    private val _isVerifyingUcc = MutableStateFlow(false)
    val isVerifyingUcc: StateFlow<Boolean> = _isVerifyingUcc.asStateFlow()

    private val _pendingWriteGate = MutableStateFlow<UccWriteGateRequest?>(null)
    val pendingWriteGate: StateFlow<UccWriteGateRequest?> = _pendingWriteGate.asStateFlow()

    private var pendingNewUcc1Args: Triple<IpCollateralAsset, String, String>? = null
    private var pendingWebhookDispatchArgs: Pair<String, NexusCapitalizationEntryEntity>? = null

    // Data streams
    val entities: StateFlow<List<BusinessEntity>> = repository.allEntities.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val accounts: StateFlow<List<BankingAccount>> = repository.allAccounts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val transactions: StateFlow<List<UniversalTransaction>> = repository.allTransactions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val ledgerEntries: StateFlow<List<GeneralLedgerEntry>> = repository.allLedgerEntries.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val customers: StateFlow<List<CommerceCustomer>> = repository.allCustomers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val subscriptions: StateFlow<List<CommerceSubscription>> = repository.allSubscriptions.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val invoices: StateFlow<List<CommerceInvoice>> = repository.allInvoices.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val facilities: StateFlow<List<CapitalFacility>> = repository.allFacilities.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val repayments: StateFlow<List<CapitalRepayment>> = repository.allRepayments.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val collateralAssets: StateFlow<List<IpCollateralAsset>> = repository.allCollateralAssets.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val uccFilings: StateFlow<List<UccFilingRecord>> = repository.allUccFilings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val uccAdapters: StateFlow<List<UccVerificationAdapterEntity>> = repository.allUccAdapters.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val uccVerificationLogs: StateFlow<List<UccVerificationLogEntity>> = repository.allUccVerificationLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val nexusEntries: StateFlow<List<NexusCapitalizationEntryEntity>> = repository.allNexusEntries.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val agentLogs: StateFlow<List<MetaMuseAgentLog>> = repository.allAgentLogs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val realMarketSummary = repository.realMarketSummary.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )

    val zoraRealTokens = repository.allZoraRealTokens.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val licensingTiers = repository.allLicensingTiers.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val techIntegrations = repository.allTechIntegrations.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    val stagedOutreachPosts = repository.allStagedOutreachPosts.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun navigateTo(section: FinOsNavSection) {
        _currentSection.value = section
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun triggerFounderMfaPrompt(show: Boolean) {
        _founderMfaActive.value = show
    }

    // --- Action Methods ---

    fun transferFunds(
        sourceAccountId: String,
        destAccountId: String,
        amountCents: Long,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val result = repository.transferFunds(sourceAccountId, destAccountId, amountCents, notes)
            _statusMessage.value = result.message
            if (result.success) {
                repository.recordFounderMfaAuthorization("Inter-Entity Bank Transfer", amountCents)
            }
        }
    }

    fun tokenizeIpAsset(
        title: String,
        creator: String,
        category: String,
        declaredValuationCents: Long,
        royaltyBps: Int = 500,
        tokenStandard: String = "ERC721"
    ) {
        viewModelScope.launch {
            val result = repository.tokenizeIpAsset(title, creator, category, declaredValuationCents, royaltyBps, tokenStandard)
            _statusMessage.value = result.message
            if (result.success) {
                repository.recordFounderMfaAuthorization("Base Mainnet IP Tokenization", declaredValuationCents)
            }
        }
    }

    fun setTargetBaseChain(chainId: Long) {
        val target = if (chainId == 84532L) 84532L else 8453L
        _selectedBaseChainId.value = target
        repository.setTargetBaseChain(target)
        _statusMessage.value = if (target == 84532L) {
            "Switched Read-Only RPC target to Base Sepolia (84532)."
        } else {
            "Switched Read-Only RPC target to Base Mainnet (8453)."
        }
    }

    fun fileUcc1Statement(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String
    ) {
        requestWriteGateNewUcc1(asset, debtorName, debtorState)
    }

    fun createDraftUccFiling(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String,
        filingType: String = "UCC_1"
    ) {
        viewModelScope.launch {
            val result = repository.createDraftUccFiling(asset, debtorName, debtorState, filingType)
            _statusMessage.value = result.message
        }
    }

    fun validateUccFiling(filing: UccFilingRecord) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val result = repository.validateUccFilingWithAdapter(filing)
            _isVerifyingUcc.value = false
            _statusMessage.value = result.message
        }
    }

    fun requestWriteGateNewUcc1(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String
    ) {
        val (jurisdiction, fee) = repository.uccEngine.routeJurisdiction(debtorState)
        pendingNewUcc1Args = Triple(asset, debtorName, debtorState)
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "Record UCC-1 Financing Statement",
            actionType = "RECORD_UCC1",
            filingId = null,
            filingNumber = "$jurisdiction-2026-NEW",
            jurisdictionCode = jurisdiction,
            debtorName = debtorName,
            collateralAssetId = asset.id,
            collateralTitle = asset.title,
            statutoryFeeCents = fee,
            targetChainId = _selectedBaseChainId.value
        )
    }

    fun requestWriteGateRecordDraft(filing: UccFilingRecord) {
        pendingNewUcc1Args = null
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "Record Staged ${filing.filingType} & Anchor Lien",
            actionType = "RECORD_STAGED",
            filingId = filing.id,
            filingNumber = filing.filingNumber,
            jurisdictionCode = filing.jurisdictionCode,
            debtorName = filing.debtorName,
            collateralAssetId = filing.collateralAssetId,
            collateralTitle = filing.collateralSummary.take(64),
            statutoryFeeCents = filing.statutoryFeeCents,
            targetChainId = _selectedBaseChainId.value
        )
    }

    fun requestWriteGateUcc3Continuation(filing: UccFilingRecord) {
        pendingNewUcc1Args = null
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "File UCC-3 Statutory Continuation (+5 Years)",
            actionType = "FILE_UCC3_CONTINUATION",
            filingId = filing.id,
            filingNumber = filing.filingNumber,
            jurisdictionCode = filing.jurisdictionCode,
            debtorName = filing.debtorName,
            collateralAssetId = filing.collateralAssetId,
            collateralTitle = filing.collateralSummary.take(64),
            statutoryFeeCents = 2000L,
            targetChainId = _selectedBaseChainId.value
        )
    }

    fun requestWriteGateUcc3Amendment(filing: UccFilingRecord, amendmentSummary: String) {
        pendingNewUcc1Args = null
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "File UCC-3 Collateral Amendment",
            actionType = "FILE_UCC3_AMENDMENT",
            filingId = filing.id,
            filingNumber = filing.filingNumber,
            jurisdictionCode = filing.jurisdictionCode,
            debtorName = filing.debtorName,
            collateralAssetId = filing.collateralAssetId,
            collateralTitle = filing.collateralSummary.take(64),
            statutoryFeeCents = 2500L,
            targetChainId = _selectedBaseChainId.value,
            amendmentSummary = amendmentSummary
        )
    }

    fun requestWriteGateUcc3Termination(filing: UccFilingRecord) {
        pendingNewUcc1Args = null
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "File UCC-3 Lien Termination & Release",
            actionType = "FILE_UCC3_TERMINATION",
            filingId = filing.id,
            filingNumber = filing.filingNumber,
            jurisdictionCode = filing.jurisdictionCode,
            debtorName = filing.debtorName,
            collateralAssetId = filing.collateralAssetId,
            collateralTitle = filing.collateralSummary.take(64),
            statutoryFeeCents = 1500L,
            targetChainId = _selectedBaseChainId.value
        )
    }

    fun requestWriteGateWebhookDispatch(targetUrl: String, entry: NexusCapitalizationEntryEntity) {
        pendingNewUcc1Args = null
        pendingWebhookDispatchArgs = Pair(targetUrl, entry)
        _pendingWriteGate.value = UccWriteGateRequest(
            requestId = "WG_${System.currentTimeMillis()}",
            actionLabel = "Dispatch Signed Partner Dossier Webhook (HMAC-SHA256)",
            actionType = "DISPATCH_NEXUS_WEBHOOK",
            filingId = entry.eventId,
            filingNumber = entry.filingNumber,
            jurisdictionCode = entry.stateCode,
            debtorName = entry.debtorLegalName,
            collateralAssetId = entry.assetId,
            collateralTitle = entry.collateralDescription.take(64),
            statutoryFeeCents = 0L,
            targetChainId = _selectedBaseChainId.value,
            targetContract = "POST /api/v1/nexus/ucc-ingest -> $targetUrl",
            amendmentSummary = "X-Muse-Signature (HMAC-SHA256) • ${entry.canonicalKeccak256.take(18)}..."
        )
    }

    fun dismissWriteGateRequest() {
        _pendingWriteGate.value = null
        pendingNewUcc1Args = null
        pendingWebhookDispatchArgs = null
        _statusMessage.value = "Write-Gate request cancelled. Read-only state preserved."
    }

    fun confirmWriteGateRequest() {
        val req = _pendingWriteGate.value ?: return
        _pendingWriteGate.value = null
        viewModelScope.launch {
            when (req.actionType) {
                "RECORD_UCC1" -> {
                    val args = pendingNewUcc1Args
                    pendingNewUcc1Args = null
                    if (args != null) {
                        val res = repository.fileUcc1FinancingStatement(args.first, args.second, args.third)
                        repository.recordFounderMfaAuthorization("UCC-1 Write-Gate Recording", req.statutoryFeeCents)
                        _statusMessage.value = res.message
                    }
                }
                "RECORD_STAGED" -> {
                    val filing = uccFilings.value.firstOrNull { it.id == req.filingId }
                    if (filing != null) {
                        val res = repository.recordApprovedUccFiling(filing)
                        repository.recordFounderMfaAuthorization("UCC Staged Recording", req.statutoryFeeCents)
                        _statusMessage.value = res.message
                    }
                }
                "FILE_UCC3_CONTINUATION" -> {
                    val filing = uccFilings.value.firstOrNull { it.id == req.filingId }
                    if (filing != null) {
                        val res = repository.fileUcc3AmendmentOrContinuation(filing, isContinuation = true)
                        repository.recordFounderMfaAuthorization("UCC-3 Continuation", req.statutoryFeeCents)
                        _statusMessage.value = res.message
                    }
                }
                "FILE_UCC3_AMENDMENT" -> {
                    val filing = uccFilings.value.firstOrNull { it.id == req.filingId }
                    if (filing != null) {
                        val res = repository.fileUcc3AmendmentOrContinuation(filing, isContinuation = false, amendmentSummary = req.amendmentSummary)
                        repository.recordFounderMfaAuthorization("UCC-3 Amendment", req.statutoryFeeCents)
                        _statusMessage.value = res.message
                    }
                }
                "FILE_UCC3_TERMINATION" -> {
                    val filing = uccFilings.value.firstOrNull { it.id == req.filingId }
                    if (filing != null) {
                        val res = repository.fileUcc3Termination(filing)
                        repository.recordFounderMfaAuthorization("UCC-3 Termination", req.statutoryFeeCents)
                        _statusMessage.value = res.message
                    }
                }
                "DISPATCH_NEXUS_WEBHOOK" -> {
                    val args = pendingWebhookDispatchArgs
                    pendingWebhookDispatchArgs = null
                    if (args != null) {
                        _isVerifyingUcc.value = true
                        val res = repository.dispatchSignedDossierWebhook(args.first, args.second)
                        _isVerifyingUcc.value = false
                        repository.recordFounderMfaAuthorization("Nexus Dossier Webhook Dispatch", 0L)
                        _statusMessage.value = res.message
                    }
                }
            }
        }
    }

    fun verifyUccFiling(filing: UccFilingRecord) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.verifyUccFilingWithAdapters(filing)
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun checkUccAdapterHealth(adapterId: String) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.checkUccAdapterConnection(adapterId)
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun verifyAllUccAdaptersOnDemand() {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val adapters = uccAdapters.value
            for (adapter in adapters) {
                repository.checkUccAdapterConnection(adapter.adapterId)
            }
            _isVerifyingUcc.value = false
            _statusMessage.value = "On-demand health & RPC verification completed for ${adapters.size} UCC adapters."
        }
    }

    fun bindUccAdapterCredentials(adapterId: String, primaryId: String, secretToken: String) {
        viewModelScope.launch {
            repository.bindAdapterCredentials(adapterId, primaryId, secretToken)
            _statusMessage.value = "Session credentials bound for $adapterId (stored strictly in-memory)."
        }
    }

    fun clearUccAdapterCredentials(adapterId: String) {
        viewModelScope.launch {
            repository.clearAdapterCredentials(adapterId)
            _statusMessage.value = "Session credentials cleared for $adapterId."
        }
    }

    fun updateUccSevenState(filing: UccFilingRecord, fieldKey: String, newValue: String) {
        viewModelScope.launch {
            repository.updateUccSevenStateField(filing, fieldKey, newValue)
            _statusMessage.value = "Updated $fieldKey -> $newValue on ${filing.filingNumber}."
        }
    }

    fun saveAdapterEndpointConfig(
        adapterId: String,
        endpointUrl: String,
        environmentMode: String,
        webhookIngressUrl: String,
        timeoutSeconds: Int,
        tlsStrictMode: Boolean,
        statutoryFeeCents: Long,
        isEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.updateAdapterEndpointConfig(
                adapterId = adapterId,
                endpointUrl = endpointUrl,
                environmentMode = environmentMode,
                webhookIngressUrl = webhookIngressUrl,
                timeoutSeconds = timeoutSeconds,
                tlsStrictMode = tlsStrictMode,
                statutoryFeeCents = statutoryFeeCents,
                isEnabled = isEnabled
            )
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun addCustomStateAdapter(
        displayName: String,
        adapterCategory: String,
        jurisdictionCode: String,
        protocolType: String,
        endpointUrl: String,
        authScheme: String,
        environmentMode: String,
        statutoryFeeCents: Long
    ) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.addCustomStateAdapter(
                displayName = displayName,
                adapterCategory = adapterCategory,
                jurisdictionCode = jurisdictionCode,
                protocolType = protocolType,
                endpointUrl = endpointUrl,
                authScheme = authScheme,
                environmentMode = environmentMode,
                statutoryFeeCents = statutoryFeeCents
            )
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun toggleAdapterEnabled(adapter: UccVerificationAdapterEntity) {
        viewModelScope.launch {
            val res = repository.toggleAdapterEnabled(adapter)
            _statusMessage.value = res.message
        }
    }

    fun ingestCanonicalUccEvent(input: NexusUccDossierEngine.UccVerifiedEventInput) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.ingestCanonicalUccEvent(input)
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun verifyBaseReceiptForNexusEntry(entry: NexusCapitalizationEntryEntity, txHash: String) {
        viewModelScope.launch {
            _isVerifyingUcc.value = true
            val res = repository.verifyBaseReceiptForNexusEntry(entry, txHash)
            _isVerifyingUcc.value = false
            _statusMessage.value = res.message
        }
    }

    fun originateCapitalFacility(
        asset: IpCollateralAsset,
        borrowerEntity: String,
        counterpartyName: String,
        principalCents: Long
    ) {
        viewModelScope.launch {
            val result = repository.originateAndDisburseFacility(asset, borrowerEntity, counterpartyName, principalCents)
            _statusMessage.value = result.message
            if (result.success) {
                repository.recordFounderMfaAuthorization("Capital Facility Disbursement", principalCents)
            }
        }
    }

    fun processFacilityRepayment(repayment: CapitalRepayment, facility: CapitalFacility) {
        viewModelScope.launch {
            val success = repository.processRepayment(repayment, facility)
            if (success) {
                _statusMessage.value = "Repayment of $${repayment.totalDueCents / 100.0} processed for ${facility.facilityNumber}."
            }
        }
    }

    fun createCustomerAndSubscription(
        entityId: String,
        name: String,
        email: String,
        planName: String,
        billingInterval: String,
        amountCents: Long
    ) {
        viewModelScope.launch {
            val (cust, sub) = repository.createCustomerAndSubscription(entityId, name, email, planName, billingInterval, amountCents)
            _statusMessage.value = "Customer ${cust.name} onboarded with subscription ${sub.planName}."
        }
    }

    fun issueAndCollectInvoice(sub: CommerceSubscription, customer: CommerceCustomer) {
        viewModelScope.launch {
            val result = repository.issueAndCollectInvoice(sub, customer)
            _statusMessage.value = result.message
        }
    }

    fun runSystemAudit() {
        viewModelScope.launch {
            val report = repository.runFullSystemAudit(
                entries = ledgerEntries.value,
                accounts = accounts.value,
                assets = collateralAssets.value,
                facilities = facilities.value,
                customers = customers.value
            )
            _systemAuditReport.value = report
            _statusMessage.value = "META MUSE Audit complete: ${report.findings.size} verification checks passed."
        }
    }

    fun clearAuditReport() {
        _systemAuditReport.value = null
    }

    fun computeTrialBalance(): DoubleEntryAccountingEngine.TrialBalance {
        return repository.accountingEngine.computeTrialBalance(ledgerEntries.value)
    }

    fun computeFinancialStatements(): DoubleEntryAccountingEngine.FinancialStatements {
        return repository.accountingEngine.computeFinancialStatements(ledgerEntries.value)
    }

    fun executeSecretFlip(walletLabel: String) {
        viewModelScope.launch {
            val result = repository.executeSecretFlip(walletLabel)
            _vaultShardState.value = repository.getVaultShardState()
            _statusMessage.value = result.message
        }
    }

    fun generateStealthAddress(masterWalletAddress: String) {
        val stealth = repository.generateStealthAddress(masterWalletAddress)
        _stealthAddressResult.value = stealth
        _statusMessage.value = "New ERC-5564 Base Stealth Address derived: ${stealth.stealthAddress.take(12)}..."
    }

    fun clearStealthAddress() {
        _stealthAddressResult.value = null
    }

    fun toggleDecoyMode() {
        viewModelScope.launch {
            val decoy = repository.toggleDecoyMode()
            _isDecoyMode.value = decoy
            _vaultShardState.value = repository.getVaultShardState()
            _statusMessage.value = if (decoy) "Decoy Mode Active: High-net-worth vaults obfuscated." else "Standard Vault Mode Restored: Full vault access unlocked."
        }
    }

    fun executeTrade(
        tokenSymbol: String,
        side: String,
        amountUsdCents: Long,
        orderType: String,
        mevProtection: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.executeTrade(tokenSymbol, side, amountUsdCents, orderType, mevProtection)
            _statusMessage.value = result.message
        }
    }

    fun requestAiInsight(prompt: String) {
        viewModelScope.launch {
            _aiInsightText.value = "META MUSE is analyzing via Gemini API..."
            val insight = aiEngine.generateFinancialInsight(prompt)
            _aiInsightText.value = insight
        }
    }
}
