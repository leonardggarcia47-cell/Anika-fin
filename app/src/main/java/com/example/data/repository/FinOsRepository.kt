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
import com.example.data.model.UccFilingRecord
import com.example.data.model.UniversalTransaction
import com.example.engine.BankingAndTreasuryEngine
import com.example.engine.BaseBlockchainTokenizationEngine
import com.example.engine.CapitalFinancingEngine
import com.example.engine.CommerceRevenueEngine
import com.example.engine.DoubleEntryAccountingEngine
import com.example.engine.MetaMuseOrchestrator
import com.example.engine.UccArticle9Engine
import com.example.engine.UniversalTransactionEngine
import kotlinx.coroutines.flow.Flow

class FinOsRepository(
    val dao: FinOsDao
) {
    val transactionEngine = UniversalTransactionEngine(dao)
    val bankingEngine = BankingAndTreasuryEngine(dao, transactionEngine)
    val accountingEngine = DoubleEntryAccountingEngine()
    val commerceEngine = CommerceRevenueEngine(dao, transactionEngine)
    val capitalEngine = CapitalFinancingEngine(dao, transactionEngine)
    val blockchainEngine = BaseBlockchainTokenizationEngine(dao, transactionEngine)
    val uccEngine = UccArticle9Engine(dao, transactionEngine)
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
    val allAgentLogs: Flow<List<MetaMuseAgentLog>> = dao.getAllAgentLogs()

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
