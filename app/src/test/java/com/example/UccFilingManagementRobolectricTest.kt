package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FinOsDatabase
import com.example.data.model.IpCollateralAsset
import com.example.data.model.UccVerificationAdapterEntity
import com.example.engine.CapitalFinancingEngine
import com.example.engine.UccArticle9Engine
import com.example.engine.UniversalTransactionEngine
import com.example.ucc.UccCredentialSessionStore
import com.example.ucc.UccVerificationAdapterRegistry
import com.example.ui.screens.UccFilingManagementScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UccFilingManagementRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: FinOsDatabase
    private lateinit var txEngine: UniversalTransactionEngine
    private lateinit var uccEngine: UccArticle9Engine
    private lateinit var capitalEngine: CapitalFinancingEngine
    private lateinit var registry: UccVerificationAdapterRegistry

    private val testAsset = IpCollateralAsset(
        id = "ASSET_TEST_UCC",
        title = "PurpleMonsterVault Escrow Deed",
        creatorOrOwner = "leonardg.base.eth",
        category = "SOFTWARE_IP",
        declaredValuationCents = 10_000_000_00L,
        verifiedValuationCents = 10_000_000_00L,
        tokenContractAddress = "0x2E85106E70B556bc88dd36131A2650b1bd81dF16",
        tokenId = "79",
        perfectionStatus = "UNPERFECTED"
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FinOsDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val dao = db.finOsDao()
        txEngine = UniversalTransactionEngine(dao)
        registry = UccVerificationAdapterRegistry()
        uccEngine = UccArticle9Engine(dao, txEngine, registry)
        capitalEngine = CapitalFinancingEngine(dao, txEngine)

        UccCredentialSessionStore.clearCredentials("WA_DOL_UCC_XML")
        UccCredentialSessionStore.clearCredentials("GA_GSCCCA_UCC_API")
        UccCredentialSessionStore.clearCredentials("NY_DOS_UCC_XML_2025")
        UccCredentialSessionStore.clearCredentials("DE_SOS_UCC_DIRECT")
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `multi-state jurisdiction routing returns statutory offices and fees`() {
        assertEquals(Pair("WA_DOL", 2500L), uccEngine.routeJurisdiction("WA"))
        assertEquals(Pair("GA_GSCCCA", 2500L), uccEngine.routeJurisdiction("Georgia"))
        assertEquals(Pair("NY_DOS", 4000L), uccEngine.routeJurisdiction("NY"))
        assertEquals(Pair("DE_SOS", 3500L), uccEngine.routeJurisdiction("DE"))
    }

    @Test
    fun `full multi-state lifecycle draft validate record continue terminate persists audit trail`() = runTest {
        val dao = db.finOsDao()
        dao.insertCollateralAsset(testAsset)

        // 1. Stage DRAFT
        val draftRes = uccEngine.createDraftFiling(testAsset, "Garcia Sounds LLC", "NY")
        assertTrue(draftRes.success)
        val draft = dao.getAllUccFilings().first().first()
        assertEquals("DRAFT", draft.status)
        assertEquals("NY_DOS", draft.jurisdictionCode)

        // 2. Validate via NY DOS XML 2025 adapter
        val valRes = uccEngine.validateFilingWithAdapter(draft)
        assertTrue(valRes.success)
        assertEquals("VALIDATED", valRes.status)
        val validated = dao.getUccFilingById(draft.id)!!
        assertEquals("VALIDATED", validated.status)

        // 3. Record via Write-Gate approval
        val recRes = uccEngine.recordApprovedFiling(validated)
        assertTrue(recRes.success)
        val recorded = dao.getUccFilingById(draft.id)!!
        assertEquals("RECORDED", recorded.status)
        assertEquals("PERFECTED", recorded.perfectionStatus)
        assertEquals("SETTLED", recorded.fundingStatus)
        assertTrue(recorded.onChainAnchorRef.contains("AnikaRWAVerifier"))

        // 4. UCC-3 Continuation (+5 Years)
        val contRes = uccEngine.fileUcc3AmendmentOrContinuation(recorded, isContinuation = true)
        assertTrue(contRes.success)
        val continuedOriginal = dao.getUccFilingById(recorded.id)!!
        assertTrue(continuedOriginal.lapseDate > recorded.lapseDate)

        // 5. UCC-3 Termination releases lien & asset
        val termRes = uccEngine.fileUcc3Termination(
            originalFilingNumber = recorded.filingNumber,
            debtorName = recorded.debtorName,
            jurisdiction = recorded.jurisdictionCode,
            originalFilingId = recorded.id
        )
        assertTrue(termRes.success)
        val terminatedOrig = dao.getUccFilingById(recorded.id)!!
        assertEquals("TERMINATED", terminatedOrig.status)
        assertEquals("RELEASED", terminatedOrig.perfectionStatus)
        assertEquals("TERMINATED", terminatedOrig.releaseStatus)

        val releasedAsset = dao.getCollateralAssetById(testAsset.id)!!
        assertEquals("RELEASED", releasedAsset.perfectionStatus)

        val logs = dao.getAllUccVerificationLogs().first()
        assertTrue(logs.size >= 4)
    }

    @Test
    fun `verification adapters enforce session credentials and NY DOS capability limits`() = runTest {
        val dao = db.finOsDao()
        FinOsDatabase.seedInitialFinOsData(dao)

        val nyAdapter = registry.getAdapterById("NY_DOS_UCC_XML_2025")!!
        assertFalse(nyAdapter.supportsDebtorSearch)
        assertTrue(nyAdapter.supportsFilingSubmission)

        val waStandby = uccEngine.checkAdapterConnection("WA_DOL_UCC_XML")
        assertEquals("STANDBY_CONFIG_REQUIRED", waStandby.status)

        UccCredentialSessionStore.setCredentials("WA_DOL_UCC_XML", "SUBSCRIBER_88", "SECRET_TOKEN_99")
        val waVerified = uccEngine.checkAdapterConnection("WA_DOL_UCC_XML")
        assertEquals("VERIFIED", waVerified.status)
        val persistedAdapter = dao.getUccAdapterById("WA_DOL_UCC_XML")!!
        assertEquals("CONFIGURED", persistedAdapter.credentialStatus)
    }

    @Test
    fun `7-state perfection matrix update persists and writes verification log`() = runTest {
        val dao = db.finOsDao()
        FinOsDatabase.seedInitialFinOsData(dao)
        val filing = dao.getAllUccFilings().first().first()

        uccEngine.updateSevenStateField(filing, "PRIORITY", "SUBORDINATED")
        val updated = dao.getUccFilingById(filing.id)!!
        assertEquals("SUBORDINATED", updated.priorityStatus)

        val logs = dao.getAllUccVerificationLogs().first()
        assertNotNull(logs.firstOrNull { it.details.contains("PRIORITY") && it.details.contains("SUBORDINATED") })
    }

    @Test
    fun `capital engine refuses collateral draws exceeding 40 percent LTV ceiling and logs refusal`() = runTest {
        val dao = db.finOsDao()
        dao.insertCollateralAsset(testAsset)

        // Attempt 50% LTV draw ($5M on $10M asset) -> exceeds strict 40% ceiling
        val res = capitalEngine.originateAndDisburseFacility(
            asset = testAsset,
            borrowerEntity = "GARCIA SOUNDS LLC",
            counterpartyName = "Syndicate Test",
            principalCents = 5_000_000_00L
        )
        assertFalse(res.success)
        assertTrue(res.message.contains("40.0%"))

        val logs = dao.getAllAgentLogs().first()
        assertTrue(logs.any { it.decision == "FLAGGED" && it.summary.contains("40.0%") })
    }

    @Test
    fun `UccFilingManagementScreen filters multi-state filings and switches adapter tab`() {
        val dao = db.finOsDao()
        val (filings, adapters, logs, assets) = kotlinx.coroutines.runBlocking {
            FinOsDatabase.seedInitialFinOsData(dao)
            listOf(
                dao.getAllUccFilings().first(),
                dao.getAllUccAdapters().first(),
                dao.getAllUccVerificationLogs().first(),
                dao.getAllCollateralAssets().first()
            )
        }
        @Suppress("UNCHECKED_CAST")
        val typedFilings = filings as List<com.example.data.model.UccFilingRecord>
        @Suppress("UNCHECKED_CAST")
        val typedAdapters = adapters as List<UccVerificationAdapterEntity>
        @Suppress("UNCHECKED_CAST")
        val typedLogs = logs as List<com.example.data.model.UccVerificationLogEntity>
        @Suppress("UNCHECKED_CAST")
        val typedAssets = assets as List<IpCollateralAsset>

        composeRule.setContent {
            MyApplicationTheme {
                UccFilingManagementScreen(
                    assets = typedAssets,
                    uccFilings = typedFilings,
                    uccAdapters = typedAdapters,
                    verificationLogs = typedLogs,
                    selectedBaseChainId = 8453L,
                    isVerifying = false,
                    onSelectBaseChain = {},
                    onCreateDraft = { _, _, _ -> },
                    onSubmitNewUcc1WriteGate = { _, _, _ -> },
                    onValidateFiling = {},
                    onRecordDraftWriteGate = {},
                    onVerifyFilingWithAdapters = {},
                    onRequestUcc3Continuation = {},
                    onRequestUcc3Amendment = { _, _ -> },
                    onRequestUcc3Termination = {},
                    onUpdateSevenState = { _, _, _ -> },
                    onCheckAdapterHealth = {},
                    onVerifyAllAdaptersOnDemand = {},
                    onBindAdapterCredentials = { _, _, _ -> },
                    onClearAdapterCredentials = {}
                )
            }
        }

        composeRule.onNodeWithText("Multi-State Filing & Perfection Management").assertIsDisplayed()
        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasText("WA_DOL-2026-992144"))
        composeRule.onNodeWithText("WA_DOL-2026-992144").assertIsDisplayed()

        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("ucc_filter_jurisdiction_NY_DOS"))
        composeRule.onNodeWithTag("ucc_filter_jurisdiction_NY_DOS").performClick()
        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasText("NY_DOS-2026-883210-DRF"))
        composeRule.onNodeWithText("NY_DOS-2026-883210-DRF").assertIsDisplayed()

        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasTestTag("ucc_subtab_adapters"))
        composeRule.onNodeWithTag("ucc_subtab_adapters").performClick()
        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasText("WA DOL B2G XML Gateway"))
        composeRule.onNodeWithText("WA DOL B2G XML Gateway").assertIsDisplayed()
        composeRule.onNodeWithTag("ucc_management_lazy_list")
            .performScrollToNode(androidx.compose.ui.test.hasText("Base L2 AnikaRWAVerifier (Read-Only RPC)"))
        composeRule.onNodeWithText("Base L2 AnikaRWAVerifier (Read-Only RPC)").assertIsDisplayed()
    }
}
