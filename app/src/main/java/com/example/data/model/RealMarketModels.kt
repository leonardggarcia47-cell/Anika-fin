package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "real_market_summary")
data class RealMarketSummary(
    @PrimaryKey val id: String = "real_market_main",
    val settledUsd: Double = 0.0,
    val storeOrdersCount: Int = 0,
    val externalRealizedProfitUsd: Double = 0.0,
    val totalTokensCount: Int = 334,
    val totalMarketCapUsd: Double = 8977.97,
    val activeStoreProducts: Int = 30,
    val draftStoreProducts: Int = 3,
    val storefrontName: String = "ANIKA INC Admin-only",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "zora_real_tokens")
data class ZoraRealToken(
    @PrimaryKey val rank: Int,
    val tokenName: String,
    val holders: Int,
    val marketCapUsd: Double,
    val volumeUsd: Double,
    val zoraPoolUrl: String,
    val baseScanUrl: String
)

@Entity(tableName = "store_licensing_tiers")
data class StoreLicensingTier(
    @PrimaryKey val id: String,
    val tierName: String, // "Song/Sync", "Episode", "Season"
    val priceUsd: Double,
    val description: String,
    val status: String = "ACTIVE_ADMIN_GATED"
)

@Entity(tableName = "tech_integrations")
data class TechIntegrationModule(
    @PrimaryKey val id: String,
    val moduleName: String, // "Suno AI Music", "Spotify Distribution", "JumpStr Automation"
    val status: String, // "CONNECTED_ACTIVE", "STAGED", "VERIFIED"
    val description: String,
    val metricsSummary: String
)

@Entity(tableName = "staged_outreach_posts")
data class StagedOutreachPost(
    @PrimaryKey val id: String,
    val channel: String, // "Suno", "Spotify", "Zora", "Social Media"
    val contentSummary: String,
    val approvalStatus: String = "STAGED_AWAITING_LEONARD_APPROVAL",
    val createdAt: Long = System.currentTimeMillis()
)
