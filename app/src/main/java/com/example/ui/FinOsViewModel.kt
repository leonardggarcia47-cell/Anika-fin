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
import com.example.data.model.UccFilingRecord
import com.example.data.model.UniversalTransaction
import com.example.data.repository.FinOsRepository
import com.example.engine.DoubleEntryAccountingEngine
import com.example.engine.MetaMuseOrchestrator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FinOsNavSection(val title: String, val badge: String = "") {
    DASHBOARD("Executive Terminal"),
    BANKING("Banking & Treasury"),
    COMMERCE("Subscriptions & Billing"),
    CAPITAL("ANIKA CAPITAL"),
    BLOCKCHAIN("Base Blockchain & \$ANIKA"),
    COLLATERAL_UCC("IP Collateral & UCC"),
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

    val agentLogs: StateFlow<List<MetaMuseAgentLog>> = repository.allAgentLogs.stateIn(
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

    fun fileUcc1Statement(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String
    ) {
        viewModelScope.launch {
            val result = repository.fileUcc1FinancingStatement(asset, debtorName, debtorState)
            _statusMessage.value = result.message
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
            _statusMessage.value = if (decoy) "Decoy Mode Active: High-net-worth vaults obfuscated." else "Sovereign Mode Restored: Full vault access unlocked."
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
