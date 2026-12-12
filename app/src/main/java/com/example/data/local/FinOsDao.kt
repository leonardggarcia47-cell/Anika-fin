package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import com.example.data.model.RealMarketSummary
import com.example.data.model.StagedOutreachPost
import com.example.data.model.StoreLicensingTier
import com.example.data.model.TechIntegrationModule
import com.example.data.model.UccFilingRecord
import com.example.data.model.UccVerificationAdapterEntity
import com.example.data.model.UccVerificationLogEntity
import com.example.data.model.UniversalTransaction
import com.example.data.model.ZoraRealToken
import kotlinx.coroutines.flow.Flow

@Dao
interface FinOsDao {

    // --- Business Entities ---
    @Query("SELECT * FROM business_entities ORDER BY createdAt ASC")
    fun getAllEntities(): Flow<List<BusinessEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntities(entities: List<BusinessEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntity(entity: BusinessEntity)

    // --- Banking Accounts ---
    @Query("SELECT * FROM banking_accounts ORDER BY accountType ASC")
    fun getAllAccounts(): Flow<List<BankingAccount>>

    @Query("SELECT * FROM banking_accounts WHERE entityId = :entityId")
    fun getAccountsForEntity(entityId: String): Flow<List<BankingAccount>>

    @Query("SELECT * FROM banking_accounts WHERE id = :id LIMIT 1")
    suspend fun getAccountById(id: String): BankingAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<BankingAccount>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: BankingAccount)

    @Update
    suspend fun updateAccount(account: BankingAccount)

    // --- Universal Transactions ---
    @Query("SELECT * FROM universal_transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<UniversalTransaction>>

    @Query("SELECT * FROM universal_transactions WHERE category = :category ORDER BY timestamp DESC")
    fun getTransactionsByCategory(category: String): Flow<List<UniversalTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: UniversalTransaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<UniversalTransaction>)

    // --- General Ledger ---
    @Query("SELECT * FROM general_ledger_entries ORDER BY timestamp DESC, entryNumber DESC")
    fun getAllLedgerEntries(): Flow<List<GeneralLedgerEntry>>

    @Query("SELECT * FROM general_ledger_entries WHERE txId = :txId")
    fun getLedgerEntriesForTx(txId: String): Flow<List<GeneralLedgerEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerEntries(entries: List<GeneralLedgerEntry>)

    // --- Commerce: Customers, Subscriptions, Invoices ---
    @Query("SELECT * FROM commerce_customers ORDER BY createdAt DESC")
    fun getAllCustomers(): Flow<List<CommerceCustomer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CommerceCustomer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(customers: List<CommerceCustomer>)

    @Query("SELECT * FROM commerce_subscriptions ORDER BY currentPeriodEnd ASC")
    fun getAllSubscriptions(): Flow<List<CommerceSubscription>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(sub: CommerceSubscription)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriptions(subs: List<CommerceSubscription>)

    @Query("SELECT * FROM commerce_invoices ORDER BY dueDate ASC")
    fun getAllInvoices(): Flow<List<CommerceInvoice>>

    @Query("SELECT * FROM commerce_invoices WHERE status = 'ISSUED' ORDER BY dueDate ASC")
    fun getOutstandingInvoices(): Flow<List<CommerceInvoice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: CommerceInvoice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(invoices: List<CommerceInvoice>)

    @Update
    suspend fun updateInvoice(invoice: CommerceInvoice)

    // --- Capital Facilities & Repayments ---
    @Query("SELECT * FROM capital_facilities ORDER BY createdAt DESC")
    fun getAllFacilities(): Flow<List<CapitalFacility>>

    @Query("SELECT * FROM capital_facilities WHERE id = :id LIMIT 1")
    suspend fun getFacilityById(id: String): CapitalFacility?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacility(facility: CapitalFacility)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFacilities(facilities: List<CapitalFacility>)

    @Update
    suspend fun updateFacility(facility: CapitalFacility)

    @Query("SELECT * FROM capital_repayments WHERE facilityId = :facilityId ORDER BY installmentNumber ASC")
    fun getRepaymentsForFacility(facilityId: String): Flow<List<CapitalRepayment>>

    @Query("SELECT * FROM capital_repayments ORDER BY dueDate ASC")
    fun getAllRepayments(): Flow<List<CapitalRepayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepayments(repayments: List<CapitalRepayment>)

    @Update
    suspend fun updateRepayment(repayment: CapitalRepayment)

    // --- IP Collateral Assets ---
    @Query("SELECT * FROM ip_collateral_assets ORDER BY verifiedValuationCents DESC")
    fun getAllCollateralAssets(): Flow<List<IpCollateralAsset>>

    @Query("SELECT * FROM ip_collateral_assets WHERE id = :id LIMIT 1")
    suspend fun getCollateralAssetById(id: String): IpCollateralAsset?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollateralAsset(asset: IpCollateralAsset)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollateralAssets(assets: List<IpCollateralAsset>)

    @Update
    suspend fun updateCollateralAsset(asset: IpCollateralAsset)

    // --- UCC Filings, Adapters & Verification Logs ---
    @Query("SELECT * FROM ucc_filing_records ORDER BY filingDate DESC")
    fun getAllUccFilings(): Flow<List<UccFilingRecord>>

    @Query("SELECT * FROM ucc_filing_records WHERE id = :id LIMIT 1")
    suspend fun getUccFilingById(id: String): UccFilingRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccFiling(record: UccFilingRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccFilings(records: List<UccFilingRecord>)

    @Update
    suspend fun updateUccFiling(record: UccFilingRecord)

    @Query("SELECT * FROM ucc_verification_adapters ORDER BY adapterCategory ASC, jurisdictionCode ASC")
    fun getAllUccAdapters(): Flow<List<UccVerificationAdapterEntity>>

    @Query("SELECT * FROM ucc_verification_adapters WHERE adapterId = :adapterId LIMIT 1")
    suspend fun getUccAdapterById(adapterId: String): UccVerificationAdapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccAdapter(adapter: UccVerificationAdapterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccAdapters(adapters: List<UccVerificationAdapterEntity>)

    @Update
    suspend fun updateUccAdapter(adapter: UccVerificationAdapterEntity)

    @Query("SELECT * FROM ucc_verification_logs ORDER BY timestamp DESC")
    fun getAllUccVerificationLogs(): Flow<List<UccVerificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccVerificationLog(log: UccVerificationLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUccVerificationLogs(logs: List<UccVerificationLogEntity>)

    // --- Nexus Capitalization Ledger & Partner Submission Dossiers ---
    @Query("SELECT * FROM nexus_capitalization_ledger ORDER BY ingestedAt DESC")
    fun getAllNexusEntries(): Flow<List<NexusCapitalizationEntryEntity>>

    @Query("SELECT * FROM nexus_capitalization_ledger WHERE eventId = :eventId LIMIT 1")
    suspend fun getNexusEntryByEventId(eventId: String): NexusCapitalizationEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNexusEntry(entry: NexusCapitalizationEntryEntity)

    @Update
    suspend fun updateNexusEntry(entry: NexusCapitalizationEntryEntity)

    // --- META MUSE Logs ---
    @Query("SELECT * FROM meta_muse_agent_logs ORDER BY timestamp DESC")
    fun getAllAgentLogs(): Flow<List<MetaMuseAgentLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgentLog(log: MetaMuseAgentLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgentLogs(logs: List<MetaMuseAgentLog>)

    // --- Real Market & Tech Integrations ---
    @Query("SELECT * FROM real_market_summary LIMIT 1")
    fun getRealMarketSummary(): Flow<RealMarketSummary?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRealMarketSummary(summary: RealMarketSummary)

    @Query("SELECT * FROM zora_real_tokens ORDER BY rank ASC")
    fun getAllZoraRealTokens(): Flow<List<ZoraRealToken>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZoraRealTokens(tokens: List<ZoraRealToken>)

    @Query("SELECT * FROM store_licensing_tiers ORDER BY priceUsd DESC")
    fun getAllLicensingTiers(): Flow<List<StoreLicensingTier>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLicensingTiers(tiers: List<StoreLicensingTier>)

    @Query("SELECT * FROM tech_integrations")
    fun getAllTechIntegrations(): Flow<List<TechIntegrationModule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechIntegrations(modules: List<TechIntegrationModule>)

    @Query("SELECT * FROM staged_outreach_posts ORDER BY createdAt DESC")
    fun getAllStagedOutreachPosts(): Flow<List<StagedOutreachPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStagedOutreachPosts(posts: List<StagedOutreachPost>)
}
