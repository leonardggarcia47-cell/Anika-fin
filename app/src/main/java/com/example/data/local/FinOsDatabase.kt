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
        UccVerificationAdapterEntity::class,
        UccVerificationLogEntity::class,
        NexusCapitalizationEntryEntity::class,
        MetaMuseAgentLog::class,
        RealMarketSummary::class,
        ZoraRealToken::class,
        StoreLicensingTier::class,
        TechIntegrationModule::class,
        StagedOutreachPost::class
    ],
    version = 4,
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
                    ledgerBalanceCents = 0L,
                    availableBalanceCents = 0L,
                    isExternal = false
                ),
                BankingAccount(
                    id = "ACC_ANIKA_OPERATING",
                    entityId = "ENTITY_ANIKA_PARENT",
                    accountName = "ANIKA Global Operations",
                    accountNumberMask = "••••9124",
                    routingNumberMask = "••••0119",
                    accountType = "OPERATING",
                    ledgerBalanceCents = 0L,
                    availableBalanceCents = 0L,
                    isExternal = true,
                    externalProvider = "JP Morgan Chase Commercial API"
                )
            )
            dao.insertAccounts(accounts)

            val realMarketSummary = RealMarketSummary(
                settledUsd = 0.0,
                storeOrdersCount = 0,
                externalRealizedProfitUsd = 0.0,
                totalTokensCount = 334,
                totalMarketCapUsd = 8977.97,
                activeStoreProducts = 30,
                draftStoreProducts = 3,
                storefrontName = "ANIKA INC Admin-only"
            )
            dao.insertRealMarketSummary(realMarketSummary)

            val zoraTokens = listOf(
                ZoraRealToken(1, "TRUST ACCOUNT DASHBOARD - META TRUST ACCOUNT DETAILS", 12, 317.78, 25.04, "https://zora.co/base/0x1", "https://basescan.org/token/0x1"),
                ZoraRealToken(2, "Anika", 12, 50.82, 0.13, "https://zora.co/base/0x2", "https://basescan.org/token/0x2"),
                ZoraRealToken(3, "Satoshi Nakamoto (Pseudonymous individual/entity)", 8, 100.17, 0.01, "https://zora.co/base/0x3", "https://basescan.org/token/0x3"),
                ZoraRealToken(4, "Ai anika", 9, 52.07, 0.19, "https://zora.co/base/0x4", "https://basescan.org/token/0x4"),
                ZoraRealToken(5, "Anika ai", 9, 47.40, 0.07, "https://zora.co/base/0x5", "https://basescan.org/token/0x5"),
                ZoraRealToken(6, "Journal of Extreme Environmental Simulations Volume 12", 5, 115.33, 0.24, "https://zora.co/base/0x6", "https://basescan.org/token/0x6"),
                ZoraRealToken(7, "Multi-Chain Deployment: PromissoryNoteNFT", 7, 44.99, 0.00, "https://zora.co/base/0x7", "https://basescan.org/token/0x7"),
                ZoraRealToken(8, "NFTPON", 5, 62.62, 12.29, "https://zora.co/base/0x8", "https://basescan.org/token/0x8"),
                ZoraRealToken(9, "Dead president", 5, 80.31, 0.07, "https://zora.co/base/0x9", "https://basescan.org/token/0x9"),
                ZoraRealToken(10, "Anika ai", 6, 47.30, 0.00, "https://zora.co/base/0x10", "https://basescan.org/token/0x10"),
                ZoraRealToken(11, "NFTCOLLECTION", 6, 47.30, 0.00, "https://zora.co/base/0x11", "https://basescan.org/token/0x11"),
                ZoraRealToken(12, "Anika ai", 5, 69.48, 0.03, "https://zora.co/base/0x12", "https://basescan.org/token/0x12"),
                ZoraRealToken(13, "Smart Contract Code: PromissoryNoteNFT.sol", 5, 63.71, 0.05, "https://zora.co/base/0x13", "https://basescan.org/token/0x13"),
                ZoraRealToken(14, "YA", 5, 53.63, 0.82, "https://zora.co/base/0x14", "https://basescan.org/token/0x14"),
                ZoraRealToken(15, "MISTER ROTHSCHILD'S SIGNATURE /s/ Mister Rothschild", 6, 29.87, 0.00, "https://zora.co/base/0x15", "https://basescan.org/token/0x15"),
                ZoraRealToken(16, "NFTPORN", 5, 47.60, 1.12, "https://zora.co/base/0x16", "https://basescan.org/token/0x16"),
                ZoraRealToken(17, "ANIKA AI", 6, 23.81, 0.00, "https://zora.co/base/0x17", "https://basescan.org/token/0x17"),
                ZoraRealToken(18, "HI", 5, 47.66, 0.01, "https://zora.co/base/0x18", "https://basescan.org/token/0x18"),
                ZoraRealToken(19, "HI", 5, 47.40, 0.07, "https://zora.co/base/0x19", "https://basescan.org/token/0x19"),
                ZoraRealToken(20, "YA", 5, 47.41, 0.01, "https://zora.co/base/0x20", "https://basescan.org/token/0x20"),
                ZoraRealToken(21, "HI", 5, 47.31, 0.00, "https://zora.co/base/0x21", "https://basescan.org/token/0x21"),
                ZoraRealToken(22, "META AGREEMENT DOCUMENT COLLABORATION AND INTEGRATION", 6, 21.01, 0.00, "https://zora.co/base/0x22", "https://basescan.org/token/0x22"),
                ZoraRealToken(23, "https://meta.ai/share/ip3TwV03WEQ", 5, 45.05, 0.00, "https://zora.co/base/0x23", "https://basescan.org/token/0x23"),
                ZoraRealToken(24, "Electric Lamborghini", 5, 44.71, 0.00, "https://zora.co/base/0x24", "https://basescan.org/token/0x24"),
                ZoraRealToken(25, "https://359564f5-3737-4786-b323-85748709b1d8-00-17yqom2s6pwv", 5, 40.96, 0.00, "https://zora.co/base/0x25", "https://basescan.org/token/0x25")
            )
            dao.insertZoraRealTokens(zoraTokens)

            val licensingTiers = listOf(
                StoreLicensingTier("tier_song", "Song / Sync Licensing", 10000.0, "Full sync rights for commercial media, streaming, and synchronized releases."),
                StoreLicensingTier("tier_episode", "Episode Licensing", 25000.0, "Exclusive broadcast and digital distribution rights per series episode."),
                StoreLicensingTier("tier_season", "Season Licensing", 500000.0, "Full multi-episode seasonal syndication and commercial catalog rights.")
            )
            dao.insertLicensingTiers(licensingTiers)

            val techIntegrations = listOf(
                TechIntegrationModule("tech_suno", "Suno AI Music & Stems", "CONNECTED_ACTIVE", "AI music generation, stem extraction, and high-fidelity frequency mastering.", "30 production tracks active"),
                TechIntegrationModule("tech_spotify", "Spotify Distribution", "CONNECTED_ACTIVE", "Global streaming distribution, release tracking, and royalty analytics.", "Stream tracking live"),
                TechIntegrationModule("tech_jumpstr", "JumpStr Growth Automation", "CONNECTED_ACTIVE", "Marketing automation, scaling workflows, and audience engagement pipelines.", "Workflow automation active")
            )
            dao.insertTechIntegrations(techIntegrations)

            val stagedPosts = listOf(
                StagedOutreachPost("post_01", "Suno", "New AI-generated orchestral master track release staged for distribution.", "STAGED_AWAITING_LEONARD_APPROVAL", System.currentTimeMillis()),
                StagedOutreachPost("post_02", "Spotify", "Global release album metadata and cover art package staged for syndication.", "STAGED_AWAITING_LEONARD_APPROVAL", System.currentTimeMillis()),
                StagedOutreachPost("post_03", "Zora", "New Zora pool liquidity pairing and creator drop staged for Base Mainnet.", "STAGED_AWAITING_LEONARD_APPROVAL", System.currentTimeMillis())
            )
            dao.insertStagedOutreachPosts(stagedPosts)

            val assets = listOf(
                IpCollateralAsset(
                    id = "ASSET_GARCIA_MASTER_CATALOG",
                    title = "Garcia Sounds Master Audio & Frequency Vault",
                    creatorOrOwner = "leonardg.base.eth / Garcia Sounds LLC",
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
                    id = "ASSET_PURPLE_MONSTER_VAULT",
                    title = "PurpleMonsterVault Physical & RWA Collateral Escrow",
                    creatorOrOwner = "leonardg.base.eth / ANIKA INC",
                    category = "SOFTWARE_IP",
                    declaredValuationCents = 12_000_000_00L,
                    verifiedValuationCents = 11_040_000_00L,
                    tokenContractAddress = "0x2E85106E70B556bc88dd36131A2650b1bd81dF16",
                    tokenId = "79",
                    tokenStandard = "ERC721",
                    royaltyBps = 500,
                    isPledged = false,
                    uccFilingNumber = "DE-SOS-2026-118492",
                    perfectionStatus = "PERFECTED",
                    annualRoyaltyCents = 550_000_00L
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
                    perfectionStatus = "ATTACHED",
                    annualRoyaltyCents = 720_000_00L
                )
            )
            dao.insertCollateralAssets(assets)

            val now = System.currentTimeMillis()
            val uccFilings = listOf(
                UccFilingRecord(
                    id = "UCC_REC_WA_001",
                    filingNumber = "WA_DOL-2026-992144",
                    filingType = "UCC_1",
                    debtorName = "Garcia Sounds LLC",
                    securedPartyName = "ANIKA CAPITAL & LENDING LLC",
                    jurisdictionCode = "WA_DOL",
                    collateralSummary = "Master audio catalog, frequency labs, streaming license receivables, and \$ANIKA Token royalties.",
                    statutoryFeeCents = 2500L,
                    status = "RECORDED",
                    filingDate = now - 14L * 24 * 3600 * 1000,
                    lapseDate = now + 5L * 365 * 24 * 3600 * 1000,
                    acknowledgmentReceiptUrl = "https://fortress.wa.gov/dol/ucc/verify/WA_DOL-2026-992144",
                    collateralAssetId = "ASSET_GARCIA_MASTER_CATALOG",
                    ownershipStatus = "VERIFIED",
                    attachmentStatus = "ATTACHED",
                    perfectionStatus = "PERFECTED",
                    priorityStatus = "FIRST_LIEN",
                    filingAcceptanceStatus = "ACCEPTED",
                    fundingStatus = "SETTLED",
                    releaseStatus = "ACTIVE_LIEN",
                    verificationDigest = "0x7c9a84f2b31e9d4a0812f3c4e5b6a7d8",
                    onChainAnchorRef = "base:8453:AnikaRWAVerifier:0x7c9a84f2b31e",
                    lastVerifiedAt = now - 3600_000L
                ),
                UccFilingRecord(
                    id = "UCC_REC_DE_002",
                    filingNumber = "DE_SOS-2026-118492",
                    filingType = "UCC_1",
                    debtorName = "IP-LIQUIDATOR VAULT CORP",
                    securedPartyName = "ANIKA INC (Garcia_Treasury_Node)",
                    jurisdictionCode = "DE_SOS",
                    collateralSummary = "PurpleMonsterVault escrow assets, RWA verification rights, and Base L2 smart contract deeds.",
                    statutoryFeeCents = 3500L,
                    status = "RECORDED",
                    filingDate = now - 7L * 24 * 3600 * 1000,
                    lapseDate = now + 5L * 365 * 24 * 3600 * 1000,
                    acknowledgmentReceiptUrl = "https://icis.corp.delaware.gov/ucc/verify/DE_SOS-2026-118492",
                    collateralAssetId = "ASSET_PURPLE_MONSTER_VAULT",
                    ownershipStatus = "VERIFIED",
                    attachmentStatus = "ATTACHED",
                    perfectionStatus = "PERFECTED",
                    priorityStatus = "FIRST_LIEN",
                    filingAcceptanceStatus = "ACCEPTED",
                    fundingStatus = "SETTLED",
                    releaseStatus = "ACTIVE_LIEN",
                    verificationDigest = "0x3f12b9e840c7a521d6e9b0a1c2d3e4f5",
                    onChainAnchorRef = "base:8453:AnikaRWAVerifier:0x3f12b9e840c7",
                    lastVerifiedAt = now - 7200_000L
                ),
                UccFilingRecord(
                    id = "UCC_REC_GA_003",
                    filingNumber = "GA_GSCCCA-2026-441082",
                    filingType = "UCC_1",
                    debtorName = "Garcia Sounds LLC (Atlanta Studio Unit)",
                    securedPartyName = "ANIKA CAPITAL & LENDING LLC",
                    jurisdictionCode = "GA_GSCCCA",
                    collateralSummary = "Broadcast sync licenses, studio hardware collateral, and catalog licensing agreements.",
                    statutoryFeeCents = 2500L,
                    status = "VALIDATED",
                    filingDate = now - 2L * 24 * 3600 * 1000,
                    lapseDate = now + 5L * 365 * 24 * 3600 * 1000,
                    acknowledgmentReceiptUrl = "",
                    collateralAssetId = "ASSET_3D_WORLD_NEO_SEATTLE",
                    ownershipStatus = "VERIFIED",
                    attachmentStatus = "ATTACHED",
                    perfectionStatus = "TEMPORARY",
                    priorityStatus = "FIRST_LIEN",
                    filingAcceptanceStatus = "PENDING_REVIEW",
                    fundingStatus = "ESCROW_HELD",
                    releaseStatus = "ACTIVE_LIEN",
                    verificationDigest = "0x9182ab44cd71ef092211aa33bb44cc55",
                    onChainAnchorRef = "base:8453:AnikaRWAVerifier:VALIDATED",
                    lastVerifiedAt = now - 10800_000L
                ),
                UccFilingRecord(
                    id = "UCC_REC_NY_004",
                    filingNumber = "NY_DOS-2026-883210-DRF",
                    filingType = "UCC_1",
                    debtorName = "ANIKA INC Media Syndicate NY",
                    securedPartyName = "ANIKA CAPITAL & LENDING LLC",
                    jurisdictionCode = "NY_DOS",
                    collateralSummary = "Syndicated streaming rights and Meta Muse animated series season collateral.",
                    statutoryFeeCents = 4000L,
                    status = "DRAFT",
                    filingDate = now - 1L * 24 * 3600 * 1000,
                    lapseDate = now + 5L * 365 * 24 * 3600 * 1000,
                    acknowledgmentReceiptUrl = "",
                    collateralAssetId = "ASSET_3D_WORLD_NEO_SEATTLE",
                    ownershipStatus = "VERIFIED",
                    attachmentStatus = "UNATTACHED",
                    perfectionStatus = "UNPERFECTED",
                    priorityStatus = "FIRST_LIEN",
                    filingAcceptanceStatus = "PENDING_REVIEW",
                    fundingStatus = "UNFUNDED",
                    releaseStatus = "ACTIVE_LIEN",
                    verificationDigest = "0x4400de12af9901bc3344dd55ee66ff77",
                    onChainAnchorRef = "base:8453:AnikaRWAVerifier:STAGED",
                    lastVerifiedAt = now - 14400_000L
                )
            )
            dao.insertUccFilings(uccFilings)

            val adapters = listOf(
                UccVerificationAdapterEntity(
                    adapterId = "WA_DOL_UCC_XML",
                    displayName = "WA DOL B2G XML Gateway",
                    adapterCategory = "GOVERNMENT",
                    jurisdictionCode = "WA_DOL",
                    protocolType = "B2G_XML_HTTPS",
                    endpointUrl = "https://fortress.wa.gov/dol/ucc/b2g",
                    authScheme = "SUBSCRIBER_API_KEY",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 15,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = true,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 2500L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "Washington Department of Licensing B2G XML 2.1 validator ready. Bind Subscriber ID & API Key for live dispatch."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "GA_GSCCCA_UCC_API",
                    displayName = "GA GSCCCA SOAP 1.1 Web Service",
                    adapterCategory = "GOVERNMENT",
                    jurisdictionCode = "GA_GSCCCA",
                    protocolType = "SOAP_1_1_TLS",
                    endpointUrl = "https://search.gsccca.org/ucc/webservice",
                    authScheme = "VENDOR_TOKEN",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 20,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = true,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 2500L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "SOAP 1.1 escrow validator ($25.00 statutory fee) ready. Bind Vendor Token for live dispatch."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "NY_DOS_UCC_XML_2025",
                    displayName = "NY DOS XML 2025 Web Service",
                    adapterCategory = "GOVERNMENT",
                    jurisdictionCode = "NY_DOS",
                    protocolType = "XML_2025_AUTH",
                    endpointUrl = "https://appext20.dos.ny.gov/ucc_public/ws2025",
                    authScheme = "DRAWDOWN_BASIC_AUTH",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 20,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = false,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 4000L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "NY DOS WS2025 XML submission & receipt verifier ready. Debtor search disabled per WS2025 spec."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "DE_SOS_UCC_DIRECT",
                    displayName = "DE SOS Division of Corporations",
                    adapterCategory = "GOVERNMENT",
                    jurisdictionCode = "DE_SOS",
                    protocolType = "SOS_DIRECT_API",
                    endpointUrl = "https://icis.corp.delaware.gov/ucc/api",
                    authScheme = "ENTITY_CERT",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 15,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = true,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 3500L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "UCC § 9-307(e) corporate domicile validator ready. Bind Submitter Account for live dispatch."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "CSC_GLOBAL_UCC",
                    displayName = "CSC Financial Online Commercial UCC",
                    adapterCategory = "COMMERCIAL",
                    jurisdictionCode = "MULTI_STATE_CSC",
                    protocolType = "REST_JSON_TLS",
                    endpointUrl = "https://api.cscglobal.com/ucc/v2/filings",
                    authScheme = "OAUTH2_CLIENT_CREDENTIALS",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "SANDBOX",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 15,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = true,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 3000L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "Commercial multi-jurisdiction UCC-1/UCC-3 API. Bind OAuth2 Client ID & Secret for live dispatch."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "CT_CORP_WK_UCC",
                    displayName = "Wolters Kluwer CT Lien Solutions",
                    adapterCategory = "COMMERCIAL",
                    jurisdictionCode = "MULTI_STATE_CT",
                    protocolType = "REST_XML_TLS",
                    endpointUrl = "https://api.liensolutions.com/v1/ucc/dispatch",
                    authScheme = "API_KEY_MTLS",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "SANDBOX",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 20,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = true,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 3200L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "Commercial Article 9 & SOS portfolio monitoring hub. Bind Partner API Key for live dispatch."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "ANIKA_NEXUS_INGEST",
                    displayName = "Meta Muse UCC Connect -> Nexus Bridge",
                    adapterCategory = "COMMERCIAL",
                    jurisdictionCode = "WA_NEXUS",
                    protocolType = "WEBHOOK_HMAC_SHA256",
                    endpointUrl = "https://nexus.anika.internal/api/v1/nexus/ucc-ingest",
                    authScheme = "HMAC_SHA256_SECRET",
                    credentialStatus = "CONFIGURATION_REQUIRED",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "POST /api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 10,
                    tlsStrictMode = true,
                    supportsFilingSubmission = true,
                    supportsDebtorSearch = false,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 0L,
                    lastHealthStatus = "STANDBY_CONFIG_REQUIRED",
                    lastDiagnosticMessage = "Event-driven HMAC-SHA256 webhook bridge (ucc.filing.verified). Bind HMAC signing secret in session memory."
                ),
                UccVerificationAdapterEntity(
                    adapterId = "BASE_RWA_VERIFIER",
                    displayName = "Base L2 AnikaRWAVerifier (Read-Only RPC)",
                    adapterCategory = "ONCHAIN_ANCHOR",
                    jurisdictionCode = "BASE_8453",
                    protocolType = "JSON_RPC_READONLY",
                    endpointUrl = "https://mainnet.base.org",
                    authScheme = "READ_ONLY_RPC",
                    credentialStatus = "READ_ONLY_ACTIVE",
                    environmentMode = "PRODUCTION",
                    webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
                    hmacHeaderName = "X-Muse-Signature",
                    timeoutSeconds = 10,
                    tlsStrictMode = true,
                    supportsFilingSubmission = false,
                    supportsDebtorSearch = false,
                    supportsReceiptVerification = true,
                    statutoryFeeCents = 0L,
                    lastHealthStatus = "RPC_ONLINE",
                    lastDiagnosticMessage = "Read-Only RPC (eth_blockNumber / eth_getBalance / eth_getTransactionReceipt) bound to leonardg.base.eth. Write Gate enforced."
                )
            )
            dao.insertUccAdapters(adapters)

            val seedDossier = com.example.engine.NexusUccDossierEngine.buildCanonicalSeedEntry(now)
            dao.insertNexusEntry(seedDossier)

            val initialVerificationLogs = listOf(
                UccVerificationLogEntity(
                    id = "VLOG_SEED_001",
                    filingNumber = "WA_DOL-2026-992144",
                    adapterId = "BASE_RWA_VERIFIER",
                    jurisdictionCode = "BASE_8453",
                    actionType = "ONCHAIN_ANCHOR_CHECK",
                    resultStatus = "VERIFIED",
                    signatureOrDigest = "0x7c9a84f2b31e9d4a0812f3c4e5b6a7d8",
                    details = "AnikaRWAVerifier & PurpleMonsterVault collateral perfection verified under 40% LTV guardrail.",
                    timestamp = now - 3600_000L
                ),
                UccVerificationLogEntity(
                    id = "VLOG_SEED_002",
                    filingNumber = "2026-345-8812-4",
                    adapterId = "ANIKA_NEXUS_INGEST",
                    jurisdictionCode = "WA_NEXUS",
                    actionType = "NEXUS_INGEST",
                    resultStatus = "VERIFIED",
                    signatureOrDigest = seedDossier.canonicalKeccak256,
                    details = "Ingested ucc.filing.verified (evt_ucc_20261211_98338) for ANIKA-IP-0001 ($100,000,000.00) -> Partner Dossier compiled.",
                    timestamp = now - 5400_000L
                )
            )
            dao.insertUccVerificationLogs(initialVerificationLogs)
        }
    }
}
