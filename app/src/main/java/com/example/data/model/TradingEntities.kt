package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ANIKA Agentic Trading Desk & MEV Protection Models
 */
@Entity(tableName = "agent_trade_orders")
data class AgentTradeOrder(
    @PrimaryKey val id: String,
    val tokenSymbol: String, // e.g. "ANIKA", "WETH", "USDC", "CBETH"
    val orderType: String, // "MARKET", "LIMIT", "TWAP", "MEV_PROTECTED_SNIPER"
    val side: String, // "BUY", "SELL"
    val amountUsdCents: Long,
    val executionPriceUsd: Double,
    val gasPriceGwei: Double = 0.001,
    val mevProtectionActive: Boolean = true,
    val status: String = "EXECUTED", // "PENDING", "EXECUTED", "CANCELLED"
    val txHash: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dex_pool_metrics")
data class DexPoolMetric(
    @PrimaryKey val poolPair: String, // e.g. "ANIKA/USDC", "WETH/USDC"
    val liquidityUsd: Double,
    val volume24hUsd: Double,
    val currentPriceUsd: Double,
    val priceChange24hPct: Double,
    val feeBps: Int = 30 // 0.3%
)
