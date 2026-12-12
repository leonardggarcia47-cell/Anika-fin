package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.FinOsDatabase
import com.example.data.model.NexusCapitalizationEntryEntity
import com.example.data.model.UccVerificationAdapterEntity
import com.example.engine.NexusUccDossierEngine
import com.example.engine.UccArticle9Engine
import com.example.engine.UniversalTransactionEngine
import com.example.ucc.UccCredentialSessionStore
import com.example.ucc.UccVerificationAdapterRegistry
import com.example.ui.screens.StateAdapterManagementScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
class StateAdapterManagementRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: FinOsDatabase
    private lateinit var txEngine: UniversalTransactionEngine
    private lateinit var registry: UccVerificationAdapterRegistry
    private lateinit var uccEngine: UccArticle9Engine
    private lateinit var nexusEngine: NexusUccDossierEngine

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
        nexusEngine = NexusUccDossierEngine(dao, registry)

        UccCredentialSessionStore.clearCredentials("CSC_GLOBAL_UCC")
        UccCredentialSessionStore.clearCredentials("CT_CORP_WK_UCC")
        UccCredentialSessionStore.clearCredentials("ANIKA_NEXUS_INGEST")
        UccCredentialSessionStore.clearCredentials("WA_DOL_UCC_XML")
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `database seeds commercial government and nexus bridge adapters plus ANIKA-IP-0001 ledger entry`() = runTest {
        val dao = db.finOsDao()
        FinOsDatabase.seedInitialFinOsData(dao)

        val adapters = dao.getAllUccAdapters().first()
        assertTrue(adapters.any { it.adapterId == "CSC_GLOBAL_UCC" && it.adapterCategory == "COMMERCIAL" })
        assertTrue(adapters.any { it.adapterId == "CT_CORP_WK_UCC" && it.adapterCategory == "COMMERCIAL" })
        assertTrue(adapters.any { it.adapterId == "ANIKA_NEXUS_INGEST" && it.adapterCategory == "COMMERCIAL" })
        assertTrue(adapters.any { it.adapterId == "WA_DOL_UCC_XML" && it.adapterCategory == "GOVERNMENT" })
        assertTrue(adapters.any { it.adapterId == "BASE_RWA_VERIFIER" && it.adapterCategory == "ONCHAIN_ANCHOR" })

        val nexusEntries = dao.getAllNexusEntries().first()
        val seed = nexusEntries.firstOrNull { it.eventId == "evt_ucc_20261211_98338" }
        assertNotNull(seed)
        assertEquals("2026-345-8812-4", seed!!.filingNumber)
        assertEquals("ANIKA-IP-0001", seed.assetId)
        assertEquals("2031-12-11", seed.lapseDateIso)
        assertEquals(10_000_000_000L, seed.appraisedValueCents)
        val dossier = org.json.JSONObject(seed.compiledDossierJson)
        assertEquals("ANIKA_NEXUS_PARTNER_DOSSIER_V1", dossier.getString("dossier_schema"))
        assertEquals("Leonard Joseph Garcia", dossier.getString("custodian_manager"))
        assertEquals("432 Hz Reference Pitch / 528 Hz Harmonic Center", dossier.getString("frequency_standard"))
        assertEquals("leonardg.base.eth", dossier.getJSONObject("settlement_network").getString("primary_ens"))
        assertTrue(dossier.getString("operating_entities").contains("Anika Incorporated"))
    }

    @Test
    fun `configuring commercial and government endpoints enforces TLS strict and persists changes`() = runTest {
        val dao = db.finOsDao()
        FinOsDatabase.seedInitialFinOsData(dao)

        // Reject http:// when TLS Strict Mode is enabled
        val rejected = uccEngine.updateAdapterEndpointConfig(
            adapterId = "CSC_GLOBAL_UCC",
            endpointUrl = "http://insecure.cscglobal.com/ucc",
            environmentMode = "PRODUCTION",
            webhookIngressUrl = "/api/v1/nexus/ucc-ingest",
            timeoutSeconds = 25,
            tlsStrictMode = true,
            statutoryFeeCents = 3500L,
            isEnabled = true
        )
        assertFalse(rejected.success)
        assertTrue(rejected.message.contains("TLS Strict Mode"))

        // Bind session secret & update valid https:// endpoint
        UccCredentialSessionStore.setCredentials("CSC_GLOBAL_UCC", "CSC_PARTNER_01", "OAUTH_SECRET_XYZ")
        val updated = uccEngine.updateAdapterEndpointConfig(
            adapterId = "CSC_GLOBAL_UCC",
            endpointUrl = "https://prod.api.cscglobal.com/ucc/v3/filings",
            environmentMode = "PRODUCTION",
            webhookIngressUrl = "https://nexus.anika.internal/api/v1/nexus/ucc-ingest",
            timeoutSeconds = 25,
            tlsStrictMode = true,
            statutoryFeeCents = 3500L,
            isEnabled = true
        )
        assertTrue(updated.success)
        assertEquals("VERIFIED", updated.status)

        val persisted = dao.getUccAdapterById("CSC_GLOBAL_UCC")!!
        assertEquals("https://prod.api.cscglobal.com/ucc/v3/filings", persisted.endpointUrl)
        assertEquals("PRODUCTION", persisted.environmentMode)
        assertEquals(25, persisted.timeoutSeconds)
        assertEquals(3500L, persisted.statutoryFeeCents)

        // Register custom state/commercial endpoint
        val customRes = uccEngine.addCustomStateAdapter(
            displayName = "CA SOS BizFileOnline UCC",
            adapterCategory = "GOVERNMENT",
            jurisdictionCode = "CA_SOS",
            protocolType = "REST_JSON_TLS",
            endpointUrl = "https://bizfileonline.sos.ca.gov/api/ucc",
            authScheme = "SUBSCRIBER_API_KEY",
            environmentMode = "PRODUCTION",
            statutoryFeeCents = 1000L
        )
        assertTrue(customRes.success)
        val all = dao.getAllUccAdapters().first()
        assertTrue(all.any { it.jurisdictionCode == "CA_SOS" && it.displayName == "CA SOS BizFileOnline UCC" })
    }

    @Test
    fun `nexus engine computes HMAC-SHA256 keccak256 and compiles institutional partner dossier`() = runTest {
        val dao = db.finOsDao()
        FinOsDatabase.seedInitialFinOsData(dao)

        UccCredentialSessionStore.setCredentials("ANIKA_NEXUS_INGEST", "MUSE_CONNECT_01", "ANIKA_HMAC_KEY_432_528")
        val input = NexusUccDossierEngine.UccVerifiedEventInput(
            eventId = "evt_ucc_20261211_99001",
            filingNumber = "2026-WA-432-528",
            filingDateIso = "2026-12-11",
            lapseDateIso = "",
            assetId = "ANIKA-IP-0002",
            appraisedValueUsd = 25_000_000.00
        )

        val canonicalPayload = NexusUccDossierEngine.buildCanonicalPayloadJson(input)
        val validSig = NexusUccDossierEngine.computeHmacSha256(canonicalPayload, "ANIKA_HMAC_KEY_432_528")
        assertTrue(NexusUccDossierEngine.verifyHmacSha256(canonicalPayload, "ANIKA_HMAC_KEY_432_528", validSig))

        // Tampered signature must fail
        val badResult = nexusEngine.ingestVerifiedUccEvent(input, providedHmacSignature = "sha256=deadbeef")
        assertFalse(badResult.success)

        // Valid signed payload ingests cleanly and computes +5 year lapse date
        val okResult = nexusEngine.ingestVerifiedUccEvent(input, providedHmacSignature = validSig)
        assertTrue(okResult.success)
        val entry = okResult.entry!!
        assertEquals("2031-12-11", entry.lapseDateIso)
        assertEquals("ENCUMBERED_FIRST_LIEN", entry.encumbranceStatus)
        assertTrue(entry.canonicalKeccak256.startsWith("0x"))
        assertEquals(66, entry.canonicalKeccak256.length)
        assertEquals(validSig, entry.hmacSignature)
        assertTrue(entry.compiledDossierJson.contains("ANIKA_NEXUS_PARTNER_DOSSIER_V1"))
        assertTrue(entry.compiledDossierJson.contains("ANIKA-IP-0002"))
    }

    @Test
    fun `StateAdapterManagementScreen filters commercial and government endpoints and opens nexus dossier`() {
        val dao = db.finOsDao()
        val (adapters, nexusEntries) = runBlocking {
            FinOsDatabase.seedInitialFinOsData(dao)
            Pair(dao.getAllUccAdapters().first(), dao.getAllNexusEntries().first())
        }

        composeRule.setContent {
            MyApplicationTheme {
                StateAdapterManagementScreen(
                    uccAdapters = adapters,
                    nexusEntries = nexusEntries,
                    selectedBaseChainId = 8453L,
                    isVerifying = false,
                    onSelectBaseChain = {},
                    onCheckAdapterHealth = {},
                    onVerifyAllAdaptersOnDemand = {},
                    onSaveEndpointConfig = { _, _, _, _, _, _, _, _ -> },
                    onAddCustomAdapter = { _, _, _, _, _, _, _, _ -> },
                    onToggleAdapterEnabled = {},
                    onBindAdapterCredentials = { _, _, _ -> },
                    onClearAdapterCredentials = {},
                    onIngestCanonicalEvent = {},
                    onVerifyBaseReceiptForEntry = { _, _ -> },
                    onRequestWebhookDispatch = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithText("State Adapter & Endpoint Registry").assertIsDisplayed()
        composeRule.onNodeWithText("GCLS").assertIsDisplayed()

        // Filter Commercial endpoints
        composeRule.onNodeWithTag("state_adapter_management_lazy_list")
            .performScrollToNode(hasTestTag("state_adapter_filter_COMMERCIAL"))
        composeRule.onNodeWithTag("state_adapter_filter_COMMERCIAL").performClick()

        composeRule.onNodeWithTag("state_adapter_management_lazy_list")
            .performScrollToNode(hasText("CSC Financial Online Commercial UCC"))
        composeRule.onNodeWithText("CSC Financial Online Commercial UCC").assertIsDisplayed()

        // Switch to Nexus & Dossier tab
        composeRule.onNodeWithTag("state_adapter_management_lazy_list")
            .performScrollToNode(hasTestTag("state_adapter_tab_nexus"))
        composeRule.onNodeWithTag("state_adapter_tab_nexus").performClick()

        composeRule.onNodeWithTag("state_adapter_management_lazy_list")
            .performScrollToNode(hasText("ANIKA-IP-0001 • 2026-345-8812-4"))
        composeRule.onNodeWithText("ANIKA-IP-0001 • 2026-345-8812-4").assertIsDisplayed()
    }
}
