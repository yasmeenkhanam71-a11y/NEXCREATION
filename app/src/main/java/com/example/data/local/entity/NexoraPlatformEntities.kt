package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prism_watchlist")
data class PrismWatchlistEntity(
    @PrimaryKey val symbol: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prism_portfolio_holdings")
data class PrismPortfolioHoldingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String,
    val quantity: Double,
    val avgBuyPriceUsd: Double,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prism_tracked_wallets")
data class PrismTrackedWalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val address: String,
    val chain: String, // "EVM", "BTC", "SOL"
    val entityType: String, // "Treasury", "Whale", "Exchange", "DeFi", "Personal"
    val riskVerdict: String = "LOW",
    val lastBalanceLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "prism_price_alerts")
data class PrismPriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val symbol: String,
    val targetPriceUsd: Double,
    val direction: String, // "ABOVE" or "BELOW"
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "solutions_briefs")
data class SolutionsBriefEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackingCode: String, // e.g. "NXR-SOL-4821"
    val clientName: String,
    val projectTitle: String,
    val serviceTrack: String,
    val selectedModulesCsv: String,
    val designTier: String,
    val minBudgetUsd: Int,
    val maxBudgetUsd: Int,
    val estimatedWeeks: Int,
    val status: String = "Brief Submitted",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "labs_item_states")
data class LabsItemStateEntity(
    @PrimaryKey val itemId: String,
    val isBookmarked: Boolean = false,
    val userNotes: String = "",
    val graduationVotes: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "academy_progress")
data class AcademyProgressEntity(
    @PrimaryKey val itemKey: String, // e.g. "book_algebra" or "paper_physics_1"
    val itemType: String, // "BOOK" or "PAPER"
    val title: String,
    val subject: String,
    val isSavedOffline: Boolean = false,
    val progressPercent: Int = 0,
    val lastScorePercent: Int? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
