package com.example.data.repository

import com.example.data.local.FinOsDao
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
import com.example.data.model.UniversalTransaction
import com.example.engine.BankingAndTreasuryEngine
import com.example.engine.BaseBlockchainTokenizationEngine
import com.example.engine.CapitalFinancingEngine
import com.example.engine.CommerceRevenueEngine
import com.example.engine.DoubleEntryAccountingEngine
import com.example.engine.MetaMuseOrchestrator
import com.example.engine.NexusUccDossierEngine
import com.example.engine.UccArticle9Engine
import com.example.engine.UniversalTransactionEngine
import com.example.ucc.UccCredentialSessionStore
import com.example.ucc.UccVerificationAdapterRegistry
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.atomic.AtomicLong

class FinOsRepository(
    val dao: FinOsDao
) {
    private val activeBaseChainId = AtomicLong(8453L)

    val adapterRegistry = UccVerificationAdapterRegistry { activeBaseChainId.get() }
    val transactionEngine = UniversalTransactionEngine(dao)
    val bankingEngine = BankingAndTreasuryEngine(dao, transactionEngine)
    val accountingEngine = DoubleEntryAccountingEngine()
    val commerceEngine = CommerceRevenueEngine(dao, transactionEngine)
    val capitalEngine = CapitalFinancingEngine(dao, transactionEngine)
    val blockchainEngine = BaseBlockchainTokenizationEngine(dao, transactionEngine)
    val uccEngine = UccArticle9Engine(dao, transactionEngine, adapterRegistry)
    val nexusEngine = NexusUccDossierEngine(dao, adapterRegistry)
    val museOrchestrator = MetaMuseOrchestrator(dao, accountingEngine)
    val flipVaultEngine = com.example.engine.FlipSecretVaultEngine(dao)
    val tradingEngine = com.example.engine.AgenticTradingDeskEngine(dao, transactionEngine)

    // Flow Accessors
    val allEntities: Flow<List<BusinessEntity>> = dao.getAllEntities()
    val allAccounts: Flow<List<BankingAccount>> = dao.getAllAccounts()
    val allTransactions: Flow<List<UniversalTransaction>> = dao.getAllTransactions()
    val allLedgerEntries: Flow<List<GeneralLedgerEntry>> = dao.getAllLedgerEntries()
    val allCustomers: Flow<List<CommerceCustomer>> = dao.getAllCustomers()
    val allSubscriptions: Flow<List<CommerceSubscription>> = dao.getAllSubscriptions()
    val allInvoices: Flow<List<CommerceInvoice>> = dao.getAllInvoices()
    val allFacilities: Flow<List<CapitalFacility>> = dao.getAllFacilities()
    val allRepayments: Flow<List<CapitalRepayment>> = dao.getAllRepayments()
    val allCollateralAssets: Flow<List<IpCollateralAsset>> = dao.getAllCollateralAssets()
    val allUccFilings: Flow<List<UccFilingRecord>> = dao.getAllUccFilings()
    val allUccAdapters: Flow<List<UccVerificationAdapterEntity>> = dao.getAllUccAdapters()
    val allUccVerificationLogs: Flow<List<UccVerificationLogEntity>> = dao.getAllUccVerificationLogs()
    val allNexusEntries: Flow<List<NexusCapitalizationEntryEntity>> = dao.getAllNexusEntries()
    val allAgentLogs: Flow<List<MetaMuseAgentLog>> = dao.getAllAgentLogs()
    val realMarketSummary = dao.getRealMarketSummary()
    val allZoraRealTokens = dao.getAllZoraRealTokens()
    val allLicensingTiers = dao.getAllLicensingTiers()
    val allTechIntegrations = dao.getAllTechIntegrations()
    val allStagedOutreachPosts = dao.getAllStagedOutreachPosts()

    fun setTargetBaseChain(chainId: Long) {
        activeBaseChainId.set(if (chainId == 84532L) 84532L else 8453L)
    }

    suspend fun transferFunds(
        sourceAccountId: String,
        destinationAccountId: String,
        amountCents: Long,
        notes: String
    ) = bankingEngine.transferFunds(sourceAccountId, destinationAccountId, amountCents, notes)

    suspend fun createCustomerAndSubscription(
        entityId: String,
        name: String,
        email: String,
        planName: String,
        billingInterval: String,
        amountCents: Long
    ) = commerceEngine.createCustomerAndSubscription(entityId, name, email, planName, billingInterval, amountCents)

    suspend fun issueAndCollectInvoice(
        subscription: CommerceSubscription,
        customer: CommerceCustomer
    ) = commerceEngine.issueAndCollectInvoice(subscription, customer)

    suspend fun originateAndDisburseFacility(
        asset: IpCollateralAsset,
        borrowerEntity: String,
        counterpartyName: String,
        principalCents: Long
    ) = capitalEngine.originateAndDisburseFacility(asset, borrowerEntity, counterpartyName, principalCents)

    suspend fun processRepayment(
        repayment: CapitalRepayment,
        facility: CapitalFacility
    ) = capitalEngine.processRepayment(repayment, facility)

    suspend fun tokenizeIpAsset(
        title: String,
        creator: String,
        category: String,
        declaredValuationCents: Long,
        royaltyBps: Int,
        tokenStandard: String
    ) = blockchainEngine.tokenizeIpAsset(title, creator, category, declaredValuationCents, royaltyBps, tokenStandard)

    suspend fun fileUcc1FinancingStatement(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String
    ) = uccEngine.fileUcc1FinancingStatement(asset, debtorName, debtorState)

    suspend fun createDraftUccFiling(
        asset: IpCollateralAsset,
        debtorName: String,
        debtorState: String,
        filingType: String = "UCC_1"
    ) = uccEngine.createDraftFiling(asset, debtorName, debtorState, filingType)

    suspend fun validateUccFilingWithAdapter(filing: UccFilingRecord) =
        uccEngine.validateFilingWithAdapter(filing)

    suspend fun recordApprovedUccFiling(filing: UccFilingRecord) =
        uccEngine.recordApprovedFiling(filing)

    suspend fun fileUcc3AmendmentOrContinuation(
        originalFiling: UccFilingRecord,
        isContinuation: Boolean,
        amendmentSummary: String = ""
    ) = uccEngine.fileUcc3AmendmentOrContinuation(originalFiling, isContinuation, amendmentSummary)

    suspend fun fileUcc3Termination(
        originalFiling: UccFilingRecord
    ) = uccEngine.fileUcc3Termination(
        originalFilingNumber = originalFiling.filingNumber,
        debtorName = originalFiling.debtorName,
        jurisdiction = originalFiling.jurisdictionCode,
        originalFilingId = originalFiling.id
    )

    suspend fun verifyUccFilingWithAdapters(filing: UccFilingRecord) =
        uccEngine.verifyFilingWithAdapters(filing)

    suspend fun checkUccAdapterConnection(adapterId: String) =
        uccEngine.checkAdapterConnection(adapterId)

    suspend fun bindAdapterCredentials(adapterId: String, primaryId: String, secretToken: String) {
        UccCredentialSessionStore.setCredentials(adapterId, primaryId, secretToken)
        uccEngine.checkAdapterConnection(adapterId)
    }

    suspend fun clearAdapterCredentials(adapterId: String) {
        UccCredentialSessionStore.clearCredentials(adapterId)
        uccEngine.checkAdapterConnection(adapterId)
    }

    suspend fun updateUccSevenStateField(
        filing: UccFilingRecord,
        fieldKey: String,
        newValue: String
    ) = uccEngine.updateSevenStateField(filing, fieldKey, newValue)

    suspend fun updateAdapterEndpointConfig(
        adapterId: String,
        endpointUrl: String,
        environmentMode: String,
        webhookIngressUrl: String,
        timeoutSeconds: Int,
        tlsStrictMode: Boolean,
        statutoryFeeCents: Long,
        isEnabled: Boolean
    ) = uccEngine.updateAdapterEndpointConfig(
        adapterId = adapterId,
        endpointUrl = endpointUrl,
        environmentMode = environmentMode,
        webhookIngressUrl = webhookIngressUrl,
        timeoutSeconds = timeoutSeconds,
        tlsStrictMode = tlsStrictMode,
        statutoryFeeCents = statutoryFeeCents,
        isEnabled = isEnabled
    )

    suspend fun addCustomStateAdapter(
        displayName: String,
        adapterCategory: String,
        jurisdictionCode: String,
        protocolType: String,
        endpointUrl: String,
        authScheme: String,
        environmentMode: String,
        statutoryFeeCents: Long
    ) = uccEngine.addCustomStateAdapter(
        displayName = displayName,
        adapterCategory = adapterCategory,
        jurisdictionCode = jurisdictionCode,
        protocolType = protocolType,
        endpointUrl = endpointUrl,
        authScheme = authScheme,
        environmentMode = environmentMode,
        statutoryFeeCents = statutoryFeeCents
    )

    suspend fun toggleAdapterEnabled(adapter: UccVerificationAdapterEntity) =
        uccEngine.toggleAdapterEnabled(adapter)

    suspend fun ingestCanonicalUccEvent(
        input: NexusUccDossierEngine.UccVerifiedEventInput,
        providedHmacSignature: String? = null
    ) = nexusEngine.ingestVerifiedUccEvent(input, providedHmacSignature)

    suspend fun verifyBaseReceiptForNexusEntry(
        entry: NexusCapitalizationEntryEntity,
        txHash: String
    ) = nexusEngine.verifyBaseReceiptForEntry(entry, txHash)

    suspend fun dispatchSignedDossierWebhook(
        targetUrl: String,
        entry: NexusCapitalizationEntryEntity
    ) = nexusEngine.dispatchSignedDossierWebhook(targetUrl, entry)

    suspend fun runFullSystemAudit(
        entries: List<GeneralLedgerEntry>,
        accounts: List<BankingAccount>,
        assets: List<IpCollateralAsset>,
        facilities: List<CapitalFacility>,
        customers: List<CommerceCustomer>
    ) = museOrchestrator.runFullSystemAudit(entries, accounts, assets, facilities, customers)

    suspend fun recordFounderMfaAuthorization(operationName: String, amountCents: Long) =
        museOrchestrator.recordFounderMfaAuthorization(operationName, amountCents)

    suspend fun executeSecretFlip(walletLabel: String) = flipVaultEngine.executeSecretFlip(walletLabel)

    fun generateStealthAddress(masterWalletAddress: String) = flipVaultEngine.generateStealthAddress(masterWalletAddress)

    suspend fun toggleDecoyMode() = flipVaultEngine.toggleDecoyMode()

    fun isDecoyMode() = flipVaultEngine.isDecoyMode()

    fun getVaultShardState() = flipVaultEngine.getCurrentVaultState()

    suspend fun executeTrade(
        tokenSymbol: String,
        side: String,
        amountUsdCents: Long,
        orderType: String,
        mevProtection: Boolean
    ) = tradingEngine.executeTrade(tokenSymbol, side, amountUsdCents, orderType, mevProtection)
}
