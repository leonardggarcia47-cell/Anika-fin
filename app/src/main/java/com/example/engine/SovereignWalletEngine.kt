package com.example.engine

import com.example.data.local.FinOsDao
import com.example.data.model.MetaMuseAgentLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.math.BigInteger
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * ANIKA INC - Sovereign & Multi-Role Wallet Manager
 *
 * Clearly separates:
 * 1. Primary Sovereign Wallet (leonardg.base.eth / 0x2E85106E70B556bc88dd36131A2650b1bd81dF16)
 * 2. ANIKA Trading Desk Wallet (0x15674F59c60A228cc138D10fe210887429ad0907)
 * 3. Muse Autonomous Wallet (0x04Eee95A7CbB9468fDA31A3C3C414dD85740BF05)
 * 4. Optional User-Connected External Watch / Signer Wallet
 *
 * Strictly event-driven on user tap (no polling timers). Session signer credentials stay
 * strictly in volatile memory and are wiped immediately on lock.
 */
class SovereignWalletEngine(
    private val dao: FinOsDao
) {
    data class WalletAccountProfile(
        val id: String,
        val name: String,
        val role: String, // "PRIMARY_SOVEREIGN", "TRADING_DESK", "MUSE_AGENT", "CONNECTED_EXTERNAL"
        val ownerLabel: String,
        val address: String,
        val ensName: String? = null,
        val isPrimary: Boolean = false,
        val isSignerUnlocked: Boolean = false,
        val liveEthBalance: String? = null,
        val lastCheckedBlock: String? = null,
        val lastRpcStatus: String = "TAP_CHECK_BALANCE" // "RPC_ONLINE", "RPC_OFFLINE", "TAP_CHECK_BALANCE"
    )

    data class WalletActionResult(
        val success: Boolean,
        val message: String
    )

    companion object {
        const val PRIMARY_WALLET_ID = "WALLET_PRIMARY_LEONARD"
        const val PRIMARY_WALLET_ADDRESS = "0x2E85106E70B556bc88dd36131A2650b1bd81dF16"
        const val PRIMARY_ENS = "leonardg.base.eth"

        const val TRADING_WALLET_ID = "WALLET_TRADING_DESK"
        const val TRADING_WALLET_ADDRESS = "0x15674F59c60A228cc138D10fe210887429ad0907"

        const val MUSE_WALLET_ID = "WALLET_MUSE_AGENT"
        const val MUSE_WALLET_ADDRESS = "0x04Eee95A7CbB9468fDA31A3C3C414dD85740BF05"

        const val BASE_MAINNET_RPC = "https://mainnet.base.org"
        const val BASE_SEPOLIA_RPC = "https://sepolia.base.org"

        private val EVM_ADDRESS_REGEX = Regex("^0x[a-fA-F0-9]{40}$")
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    // Volatile in-memory signer fingerprints (raw key material is never persisted in Room)
    private val unlockedKeyFingerprints = mutableMapOf<String, String>()

    fun initialWallets(): List<WalletAccountProfile> = listOf(
        WalletAccountProfile(
            id = PRIMARY_WALLET_ID,
            name = "LEONARD PRIMARY BASE WALLET",
            role = "PRIMARY_SOVEREIGN",
            ownerLabel = "Leonard Joseph Garcia • Custodian Anchor",
            address = PRIMARY_WALLET_ADDRESS,
            ensName = PRIMARY_ENS,
            isPrimary = true,
            isSignerUnlocked = unlockedKeyFingerprints.containsKey(PRIMARY_WALLET_ID)
        ),
        WalletAccountProfile(
            id = TRADING_WALLET_ID,
            name = "ANIKA TRADING DESK WALLET",
            role = "TRADING_DESK",
            ownerLabel = "Agentic Trading Desk (DEX / Flashbots)",
            address = TRADING_WALLET_ADDRESS,
            isPrimary = false,
            isSignerUnlocked = unlockedKeyFingerprints.containsKey(TRADING_WALLET_ID)
        ),
        WalletAccountProfile(
            id = MUSE_WALLET_ID,
            name = "MUSE AUTONOMOUS WALLET",
            role = "MUSE_AGENT",
            ownerLabel = "Meta Muse Agent System",
            address = MUSE_WALLET_ADDRESS,
            isPrimary = false,
            isSignerUnlocked = unlockedKeyFingerprints.containsKey(MUSE_WALLET_ID)
        )
    )

    fun hasAnyUnlockedSigner(): Boolean = unlockedKeyFingerprints.isNotEmpty()

    suspend fun unlockSignerSession(
        walletId: String,
        walletLabel: String,
        secretInput: String,
        pin: String
    ): WalletActionResult = withContext(Dispatchers.IO) {
        if (secretInput.trim().length < 8) {
            return@withContext WalletActionResult(false, "Enter a valid private key or keystore JSON.")
        }
        val fingerprint = sha256Short("${walletId}|${secretInput.trim()}|${pin.trim()}")
        unlockedKeyFingerprints[walletId] = fingerprint

        dao.insertAgentLog(
            MetaMuseAgentLog(
                id = "LOG_WALLET_" + UUID.randomUUID().toString().take(8).uppercase(),
                agentName = "ANIKA_WALLET_CONTROLLER",
                operationType = "SIGNER_SESSION_UNLOCK",
                summary = "Unlocked volatile signer session for $walletLabel (fingerprint $fingerprint). Read-only default upgraded to Write-Gate enabled.",
                decision = "APPROVED",
                confidenceScore = 1.0f,
                authorizedBy = "FOUNDER_LEONARD_GARCIA"
            )
        )
        WalletActionResult(true, "Signer session unlocked in volatile memory for $walletLabel ($fingerprint).")
    }

    suspend fun lockAndWipeSigner(walletId: String, walletLabel: String): WalletActionResult =
        withContext(Dispatchers.IO) {
            unlockedKeyFingerprints.remove(walletId)
            dao.insertAgentLog(
                MetaMuseAgentLog(
                    id = "LOG_WALLET_" + UUID.randomUUID().toString().take(8).uppercase(),
                    agentName = "ANIKA_WALLET_CONTROLLER",
                    operationType = "SIGNER_SESSION_LOCK",
                    summary = "Locked and wiped volatile signer session for $walletLabel. Returned to Read-Only RPC mode.",
                    decision = "APPROVED",
                    confidenceScore = 1.0f,
                    authorizedBy = "FOUNDER_LEONARD_GARCIA"
                )
            )
            WalletActionResult(true, "Locked $walletLabel and wiped volatile signer memory.")
        }

    fun buildConnectedExternalWallet(label: String, address: String): Pair<WalletAccountProfile?, WalletActionResult> {
        val cleanAddress = address.trim()
        if (!EVM_ADDRESS_REGEX.matches(cleanAddress)) {
            return Pair(null, WalletActionResult(false, "Enter a valid 0x-prefixed 40-hex EVM address."))
        }
        val cleanLabel = label.trim().ifBlank { "Connected External Base Wallet" }
        val profile = WalletAccountProfile(
            id = "WALLET_EXT_${cleanAddress.takeLast(6).uppercase()}",
            name = cleanLabel.uppercase(),
            role = "CONNECTED_EXTERNAL",
            ownerLabel = "User-Connected Base L2 Wallet",
            address = cleanAddress,
            isPrimary = false,
            isSignerUnlocked = false
        )
        return Pair(profile, WalletActionResult(true, "Connected watch wallet $cleanLabel (${cleanAddress.take(10)}...)."))
    }

    suspend fun fetchLiveBaseBalance(
        wallet: WalletAccountProfile,
        chainId: Long
    ): WalletAccountProfile = withContext(Dispatchers.IO) {
        val rpcUrl = if (chainId == 84532L) BASE_SEPOLIA_RPC else BASE_MAINNET_RPC
        val result = runCatching {
            val blockHex = executeRpc(rpcUrl, "eth_blockNumber", JSONArray())
            val balHex = executeRpc(rpcUrl, "eth_getBalance", JSONArray().put(wallet.address).put("latest"))
            Pair(blockHex, balHex)
        }.getOrNull()

        if (result?.first != null && result.second != null) {
            val blockNum = result.first!!.removePrefix("0x").toLongOrNull(16)?.toString() ?: result.first!!
            val wei = BigInteger(result.second!!.removePrefix("0x").ifBlank { "0" }, 16)
            val ethBalance = "%.6f ETH".format(wei.toDouble() / 1e18)
            wallet.copy(
                liveEthBalance = ethBalance,
                lastCheckedBlock = "#$blockNum",
                lastRpcStatus = "RPC_ONLINE"
            )
        } else {
            wallet.copy(
                lastRpcStatus = "RPC_OFFLINE"
            )
        }
    }

    private fun executeRpc(rpcUrl: String, method: String, params: JSONArray): String? {
        val payload = JSONObject().apply {
            put("jsonrpc", "2.0")
            put("id", 1)
            put("method", method)
            put("params", params)
        }
        val body = payload.toString().toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url(rpcUrl).post(body).build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val raw = resp.body?.string() ?: return@use null
            JSONObject(raw).optString("result").takeIf { it.isNotBlank() }
        }
    }

    private fun sha256Short(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return "0x" + bytes.take(6).joinToString("") { "%02x".format(it) }
    }
}
