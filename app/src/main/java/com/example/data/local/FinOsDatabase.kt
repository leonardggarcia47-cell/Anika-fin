package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BusinessEntity::class,
        BankingAccount::class,
        UniversalTransaction::class,
        GeneralLedgerEntry::class,
        CommerceCustomer::class,
        CommerceSubscription::class,
        CommerceInvoice::class,
        CapitalFacility::class,
        CapitalRepayment::class,
        IpCollateralAsset::class,
        UccFilingRecord::class,
        MetaMuseAgentLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FinOsDatabase : RoomDatabase() {

    abstract fun finOsDao(): FinOsDao

    companion object {
        @Volatile
        private var INSTANCE: FinOsDatabase? = null

        fun getInstance(context: Context): FinOsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinOsDatabase::class.java,
                    "anika_finos.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                seedInitialFinOsData(getInstance(context).finOsDao())
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedInitialFinOsData(dao: FinOsDao) {
            val entities = listOf(
                BusinessEntity(
                    id = "ENTITY_ANIKA_PARENT",
                    legalName = "ANIKA INC",
                    jurisdiction = "US-DE (Delaware)",
                    entityType = "PARENT_CORP",
                    treasuryTargetCents = 5_000_000_00L
                ),
                BusinessEntity(
                    id = "ENTITY_GARCIA_SOUNDS",
                    legalName = "GARCIA SOUNDS LLC",
                    jurisdiction = "US-WA (Washington)",
                    entityType = "SUBSIDIARY",
                    treasuryTargetCents = 1_500_000_00L
                ),
                BusinessEntity(
                    id = "ENTITY_ANIKA_CAPITAL",
                    legalName = "ANIKA CAPITAL & LENDING LLC",
                    jurisdiction = "US-DE (Delaware)",
                    entityType = "SPECIAL_PURPOSE_VEHICLE",
                    treasuryTargetCents = 10_000_000_00L
                ),
                BusinessEntity(
                    id = "ENTITY_IP_LIQUIDATOR",
                    legalName = "IP-LIQUIDATOR VAULT CORP",
                    jurisdiction = "US-WA (Washington)",
                    entityType = "SUBSIDIARY",
                    treasuryTargetCents = 2_500_000_00L
                )
            )
            dao.insertEntities(entities)

            val accounts = listOf(
                BankingAccount(
                    id = "ACC_ANIKA_TREASURY",
                    entityId = "ENTITY_ANIKA_PARENT",
                    accountName = "ANIKA Treasury Reserve",
                    accountNumberMask = "••••4829",
                    routingNumberMask = "••••0119",
                    accountType = "TREASURY",
                    ledgerBalanceCents = 12_850_000_00L,
                    availableBalanceCents = 12_850_000_00L,
                    isExternal = false
                ),
                BankingAccount(
                    id = "ACC_ANIKA_OPERATING",
                    entityId = "ENTITY_ANIKA_PARENT",
                    accountName = "ANIKA Global Operations",
                    accountNumberMask = "••••9124",
                    routingNumberMask = "••••0119",
                    accountType = "OPERATING",
                    ledgerBalanceCents = 3_420_500_00L,
                    availableBalanceCents = 3_420_500_00L,
                    isExternal = true,
                    externalProvider = "JP Morgan Chase Commercial API"
                ),
                BankingAccount(
                    id = "ACC_GARCIA_ROYALTY",
                    entityId = "ENTITY_GARCIA_SOUNDS",
                    accountName = "Garcia Sounds Royalty Pool",
                    accountNumberMask = "••••7301",
                    routingNumberMask = "••••0210",
                    accountType = "REVENUE_COLLECTION",
                    ledgerBalanceCents = 890_250_00L,
                    availableBalanceCents = 890_250_00L,
                    isExternal = false
                ),
                BankingAccount(
                    id = "ACC_CAPITAL_LENDING_VAULT",
                    entityId = "ENTITY_ANIKA_CAPITAL",
                    accountName = "ANIKA Capital Lending Facility",
                    accountNumberMask = "••••5520",
                    routingNumberMask = "••••0910",
                    accountType = "ESCROW",
                    ledgerBalanceCents = 24_750_000_00L,
                    availableBalanceCents = 24_750_000_00L,
                    isExternal = true,
                    externalProvider = "Goldman Sachs Institutional Rail"
                )
            )
            dao.insertAccounts(accounts)

            val assets = listOf(
                IpCollateralAsset(
                    id = "ASSET_GARCIA_MASTER_CATALOG",
                    title = "Garcia Sounds Master Audio & Frequency Vault",
                    creatorOrOwner = "Leonard G. Garcia / Garcia Sounds",
                    category = "MUSIC_CATALOG",
                    declaredValuationCents = 45_000_000_00L,
                    verifiedValuationCents = 42_500_000_00L,
                    tokenContractAddress = "0x8453a2284bE8A51D1488c9B72A4E02bE956C8244",
                    tokenId = "1",
                    tokenStandard = "ERC721",
                    royaltyBps = 750,
                    isPledged = true,
                    pledgedToFacilityId = "FACILITY_ANIKA_001",
                    uccFilingNumber = "WA-DOL-2026-992144",
                    perfectionStatus = "PERFECTED",
                    annualRoyaltyCents = 1_850_000_00L
                ),
                IpCollateralAsset(
                    id = "ASSET_FINOS_TRANSACTION_ENGINE",
                    title = "ANIKA Universal FinOS Patent & Core IP",
                    creatorOrOwner = "ANIKA INC",
                    category = "SOFTWARE_IP",
                    declaredValuationCents = 80_000_000_00L,
                    verifiedValuationCents = 75_000_000_00L,
                    tokenContractAddress = "0x8453b3394bE8A51D1488c9B72A4E02bE956C8255",
                    tokenId = "2",
                    tokenStandard = "ERC721",
                    royaltyBps = 500,
                    isPledged = false,
                    perfectionStatus = "ATTACHED",
                    annualRoyaltyCents = 4_200_000_00L
                ),
                IpCollateralAsset(
                    id = "ASSET_3D_WORLD_NEO_SEATTLE",
                    title = "Meta Muse Animated World: Cyber Olympia Matrix",
                    creatorOrOwner = "ANIKA INC Studio",
                    category = "ANIMATED_WORLD",
                    declaredValuationCents = 18_000_000_00L,
                    verifiedValuationCents = 16_800_000_00L,
                    tokenContractAddress = "0x8453c4404bE8A51D1488c9B72A4E02bE956C8266",
                    tokenId = "3",
                    tokenStandard = "ERC1155",
                    royaltyBps = 1000,
                    isPledged = false,
                    perfectionStatus = "UNPERFECTED",
                    annualRoyaltyCents = 720_000_00L
                )
            )
            dao.insertCollateralAssets(assets)

            val uccRecords = listOf(
                UccFilingRecord(
                    id = "UCC_REC_001",
                    filingNumber = "WA-DOL-2026-992144",
                    filingType = "UCC_1",
                    debtorName = "Garcia Sounds LLC",
                    securedPartyName = "ANIKA CAPITAL & LENDING LLC",
                    jurisdictionCode = "WA_DOL",
                    collateralSummary = "Master audio catalog, frequency sound labs, master recordings, streaming license receivables.",
                    statutoryFeeCents = 2500L,
                    status = "RECORDED",
                    acknowledgmentReceiptUrl = "https://dol.wa.gov/ucc/verify/WA-DOL-2026-992144"
                ),
                UccFilingRecord(
                    id = "UCC_REC_002",
                    filingNumber = "DE-SOS-2026-118492",
                    filingType = "UCC_1",
                    debtorName = "IP-LIQUIDATOR VAULT CORP",
                    securedPartyName = "ANIKA INC",
                    jurisdictionCode = "DE_SOS",
                    collateralSummary = "Software patent rights, algorithmic trading execution tools, and tokenized protocol vaults.",
                    statutoryFeeCents = 3500L,
                    status = "RECORDED",
                    acknowledgmentReceiptUrl = "https://corp.delaware.gov/ucc/DE-SOS-2026-118492"
                )
            )
            dao.insertUccFilings(uccRecords)

            val facilities = listOf(
                CapitalFacility(
                    id = "FACILITY_ANIKA_001",
                    facilityNumber = "AK-CREDIT-2026-01",
                    borrowerEntity = "GARCIA SOUNDS LLC",
                    counterpartyName = "Institutional Streaming Syndicate",
                    facilityType = "IP_BACKED_CREDIT",
                    principalCents = 15_000_000_00L,
                    interestRateBps = 650,
                    disbursedCents = 15_000_000_00L,
                    repaidCents = 3_750_000_00L,
                    outstandingCents = 11_250_000_00L,
                    maturityDate = System.currentTimeMillis() + 365L * 24 * 3600 * 1000,
                    collateralAssetId = "ASSET_GARCIA_MASTER_CATALOG",
                    status = "ACTIVE"
                )
            )
            dao.insertFacilities(facilities)

            val repayments = listOf(
                CapitalRepayment(
                    id = "REP_001",
                    facilityId = "FACILITY_ANIKA_001",
                    installmentNumber = 1,
                    dueDate = System.currentTimeMillis() - 30L * 24 * 3600 * 1000,
                    principalDueCents = 1_250_000_00L,
                    interestDueCents = 81_250_00L,
                    totalDueCents = 1_331_250_00L,
                    paidCents = 1_331_250_00L,
                    status = "PAID",
                    paidAt = System.currentTimeMillis() - 29L * 24 * 3600 * 1000,
                    paymentTxId = "TX_INIT_SEED_01"
                ),
                CapitalRepayment(
                    id = "REP_002",
                    facilityId = "FACILITY_ANIKA_001",
                    installmentNumber = 2,
                    dueDate = System.currentTimeMillis() + 30L * 24 * 3600 * 1000,
                    principalDueCents = 1_250_000_00L,
                    interestDueCents = 81_250_00L,
                    totalDueCents = 1_331_250_00L,
                    paidCents = 0L,
                    status = "UPCOMING"
                )
            )
            dao.insertRepayments(repayments)

            val customers = listOf(
                CommerceCustomer(
                    id = "CUST_001",
                    entityId = "ENTITY_ANIKA_PARENT",
                    name = "Vanguard Digital Media Group",
                    email = "licensing@vanguardmedia.com",
                    tier = "INSTITUTIONAL",
                    activeSubscriptionsCount = 2,
                    totalSpendCents = 480_000_00L
                ),
                CommerceCustomer(
                    id = "CUST_002",
                    entityId = "ENTITY_GARCIA_SOUNDS",
                    name = "Columbia Broadcast Systems",
                    email = "syndication@columbiabroadcast.com",
                    tier = "ENTERPRISE",
                    activeSubscriptionsCount = 1,
                    totalSpendCents = 240_000_00L
                )
            )
            dao.insertCustomers(customers)

            val subs = listOf(
                CommerceSubscription(
                    id = "SUB_001",
                    customerId = "CUST_001",
                    entityId = "ENTITY_ANIKA_PARENT",
                    planName = "FinOS Institutional API & Base Mainnet Node Access",
                    billingInterval = "MONTHLY",
                    amountCents = 25_000_00L,
                    status = "ACTIVE"
                ),
                CommerceSubscription(
                    id = "SUB_002",
                    customerId = "CUST_002",
                    entityId = "ENTITY_GARCIA_SOUNDS",
                    planName = "Garcia Sounds Broadcast Sync License - Unlimited",
                    billingInterval = "ANNUAL",
                    amountCents = 120_000_00L,
                    status = "ACTIVE"
                )
            )
            dao.insertSubscriptions(subs)

            val invoices = listOf(
                CommerceInvoice(
                    id = "INV_001",
                    subscriptionId = "SUB_001",
                    customerId = "CUST_001",
                    customerName = "Vanguard Digital Media Group",
                    invoiceNumber = "INV-2026-0891",
                    amountDueCents = 25_000_00L,
                    amountPaidCents = 25_000_00L,
                    status = "PAID",
                    paidDate = System.currentTimeMillis() - 5L * 24 * 3600 * 1000,
                    revenueRecognized = true,
                    recognizedAt = System.currentTimeMillis() - 5L * 24 * 3600 * 1000
                ),
                CommerceInvoice(
                    id = "INV_002",
                    subscriptionId = "SUB_001",
                    customerId = "CUST_001",
                    customerName = "Vanguard Digital Media Group",
                    invoiceNumber = "INV-2026-0944",
                    amountDueCents = 25_000_00L,
                    amountPaidCents = 0L,
                    status = "ISSUED"
                )
            )
            dao.insertInvoices(invoices)

            val txs = listOf(
                UniversalTransaction(
                    id = "TX_INIT_SEED_01",
                    txHash = "0x8453a9f82164b38d39e248b1049281a9f381c62981048102a94819d4810291a1",
                    originatingEntityId = "ENTITY_GARCIA_SOUNDS",
                    counterparty = "ANIKA CAPITAL & LENDING LLC",
                    category = "CAPITAL_REPAYMENT",
                    amountCents = 1_331_250_00L,
                    authType = "FOUNDER_MFA",
                    executionProvider = "ANIKA_INTERNAL_ENGINE",
                    executionReference = "REP_001",
                    settlementStatus = "RECONCILED",
                    notes = "Installment #1 paid for AK-CREDIT-2026-01"
                ),
                UniversalTransaction(
                    id = "TX_INIT_SEED_02",
                    txHash = "0x8453b7194821a8f0923847192847109283740192837401928374019283740192",
                    originatingEntityId = "ENTITY_ANIKA_PARENT",
                    counterparty = "Vanguard Digital Media Group",
                    category = "COMMERCE_BILLING",
                    amountCents = 25_000_00L,
                    authType = "SYSTEM_AUTOMATED",
                    executionProvider = "JP Morgan Chase Commercial API",
                    executionReference = "INV_001",
                    settlementStatus = "SETTLED",
                    notes = "Monthly FinOS SaaS subscription auto-collection"
                )
            )
            dao.insertTransactions(txs)

            val ledgerEntries = listOf(
                GeneralLedgerEntry(
                    id = "GL_001",
                    txId = "TX_INIT_SEED_01",
                    entryNumber = 1,
                    accountCode = "1010-CASH",
                    accountName = "ANIKA Capital Lending Facility (GS)",
                    debitCents = 1_331_250_00L,
                    creditCents = 0L,
                    entityId = "ENTITY_ANIKA_CAPITAL",
                    description = "Cash received for loan repayment"
                ),
                GeneralLedgerEntry(
                    id = "GL_002",
                    txId = "TX_INIT_SEED_01",
                    entryNumber = 2,
                    accountCode = "1300-LOANS_RECEIVABLE",
                    accountName = "Notes Receivable - Garcia Sounds",
                    debitCents = 0L,
                    creditCents = 1_250_000_00L,
                    entityId = "ENTITY_ANIKA_CAPITAL",
                    description = "Principal reduction"
                ),
                GeneralLedgerEntry(
                    id = "GL_003",
                    txId = "TX_INIT_SEED_01",
                    entryNumber = 3,
                    accountCode = "4020-INTEREST_INCOME",
                    accountName = "Interest Revenue on IP Collateral",
                    debitCents = 0L,
                    creditCents = 81_250_00L,
                    entityId = "ENTITY_ANIKA_CAPITAL",
                    description = "Interest revenue recognized"
                )
            )
            dao.insertLedgerEntries(ledgerEntries)

            val logs = listOf(
                MetaMuseAgentLog(
                    id = "LOG_001",
                    agentName = "META_MUSE_FINOS_COORDINATOR",
                    operationType = "TREASURY_REBALANCE",
                    summary = "Autonomous liquidity monitor confirmed 100% solvency across all 4 entity vaults.",
                    decision = "APPROVED",
                    confidenceScore = 0.99f
                ),
                MetaMuseAgentLog(
                    id = "LOG_002",
                    agentName = "META_MUSE_UCC_PERFECTION",
                    operationType = "COLLATERAL_VALUATION",
                    summary = "Verified WA-DOL-2026-992144 perfection standing with Washington DOL Article 9 office.",
                    decision = "APPROVED",
                    confidenceScore = 1.0f
                )
            )
            dao.insertAgentLogs(logs)
        }
    }
}
