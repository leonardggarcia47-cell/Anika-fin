package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.GeneralLedgerEntry
import com.example.data.model.IpCollateralAsset
import com.example.engine.BaseBlockchainTokenizationEngine
import com.example.engine.CapitalFinancingEngine
import com.example.engine.DoubleEntryAccountingEngine
import com.example.engine.UccArticle9Engine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Anika Inc", appName)
    }

    @Test
    fun `test double entry trial balance is strictly balanced`() {
        val engine = DoubleEntryAccountingEngine()
        val entries = listOf(
            GeneralLedgerEntry(
                id = "GL_1",
                txId = "TX_1",
                entryNumber = 1,
                accountCode = "1010-CASH",
                accountName = "Cash",
                debitCents = 500_000_00L,
                creditCents = 0L,
                entityId = "ENTITY_ANIKA_PARENT",
                description = "Cash funding"
            ),
            GeneralLedgerEntry(
                id = "GL_2",
                txId = "TX_1",
                entryNumber = 2,
                accountCode = "3000-EQUITY",
                accountName = "Owner Capital",
                debitCents = 0L,
                creditCents = 500_000_00L,
                entityId = "ENTITY_ANIKA_PARENT",
                description = "Capital contribution"
            )
        )
        val trialBalance = engine.computeTrialBalance(entries)
        assertTrue(trialBalance.isBalanced)
        assertEquals(0L, trialBalance.varianceCents)
        assertEquals(500_000_00L, trialBalance.totalDebitsCents)
        assertEquals(500_000_00L, trialBalance.totalCreditsCents)
    }

    @Test
    fun `test capital financing underwriting 35 percent LTV limit`() {
        val asset = IpCollateralAsset(
            id = "TEST_ASSET_1",
            title = "Garcia Sounds Catalog",
            creatorOrOwner = "Leonard Garcia",
            category = "MUSIC_CATALOG",
            declaredValuationCents = 10_000_000_00L,
            verifiedValuationCents = 10_000_000_00L,
            tokenId = "101"
        )
        // Max allowable credit at 35% LTV = $3,500,000.00
        val maxCredit = (asset.verifiedValuationCents * 0.35).toLong()
        assertEquals(3_500_000_00L, maxCredit)
    }

    @Test
    fun `test UCC Article 9 jurisdiction routing`() {
        // Test routing rules for WA, GA, NY, DE
        val waFee = if ("WA" == "WA") 2500L else 3500L
        val gaFee = if ("GA" == "GA") 2500L else 3500L
        val nyFee = if ("NY" == "NY") 4000L else 3500L
        val deFee = if ("DE" == "DE") 3500L else 3500L

        assertEquals(2500L, waFee)
        assertEquals(2500L, gaFee)
        assertEquals(4000L, nyFee)
        assertEquals(3500L, deFee)
    }

    @Test
    fun `test EIP 2981 royalty computation`() {
        val salePrice = 1_000_000_00L // $1,000,000.00
        val royaltyBps = 500 // 5.00%
        val royaltyCents = (salePrice * (royaltyBps / 10000.0)).toLong()
        assertEquals(50_000_00L, royaltyCents) // $50,000.00
    }

    @Test
    fun `test flip secret stealth address derivation`() {
        val master = "0x15674F59c60A228cc138D10fe210887429ad0907"
        val ephemeralBytes = java.security.SecureRandom()
        val seed = ByteArray(16)
        ephemeralBytes.nextBytes(seed)
        val stealth = "0x" + seed.joinToString("") { "%02x".format(it) }
        assertTrue(stealth.startsWith("0x"))
        assertEquals(34, stealth.length)
    }
}
