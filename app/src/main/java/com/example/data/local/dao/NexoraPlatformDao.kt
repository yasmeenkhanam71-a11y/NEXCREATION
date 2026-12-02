package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.AcademyProgressEntity
import com.example.data.local.entity.LabsItemStateEntity
import com.example.data.local.entity.PrismPortfolioHoldingEntity
import com.example.data.local.entity.PrismPriceAlertEntity
import com.example.data.local.entity.PrismTrackedWalletEntity
import com.example.data.local.entity.PrismWatchlistEntity
import com.example.data.local.entity.SolutionsBriefEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NexoraPlatformDao {

    // --- NEXORA Prism: Watchlist ---
    @Query("SELECT * FROM prism_watchlist ORDER BY addedAt DESC")
    fun observeWatchlist(): Flow<List<PrismWatchlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlistItem(item: PrismWatchlistEntity)

    @Query("DELETE FROM prism_watchlist WHERE symbol = :symbol")
    suspend fun removeWatchlistItem(symbol: String)

    // --- NEXORA Prism: Portfolio Holdings ---
    @Query("SELECT * FROM prism_portfolio_holdings ORDER BY updatedAt DESC")
    fun observePortfolioHoldings(): Flow<List<PrismPortfolioHoldingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPortfolioHolding(holding: PrismPortfolioHoldingEntity): Long

    @Query("DELETE FROM prism_portfolio_holdings WHERE id = :holdingId")
    suspend fun deletePortfolioHolding(holdingId: Long)

    // --- NEXORA Prism: Wallets ---
    @Query("SELECT * FROM prism_tracked_wallets ORDER BY createdAt DESC")
    fun observeTrackedWallets(): Flow<List<PrismTrackedWalletEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: PrismTrackedWalletEntity): Long

    @Query("UPDATE prism_tracked_wallets SET lastBalanceLabel = :balanceLabel WHERE id = :walletId")
    suspend fun updateWalletBalance(walletId: Long, balanceLabel: String)

    @Query("DELETE FROM prism_tracked_wallets WHERE id = :walletId")
    suspend fun deleteWallet(walletId: Long)

    // --- NEXORA Prism: Price Alerts ---
    @Query("SELECT * FROM prism_price_alerts ORDER BY createdAt DESC")
    fun observePriceAlerts(): Flow<List<PrismPriceAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceAlert(alert: PrismPriceAlertEntity): Long

    @Query("UPDATE prism_price_alerts SET isActive = :isActive WHERE id = :alertId")
    suspend fun togglePriceAlert(alertId: Long, isActive: Boolean)

    @Query("DELETE FROM prism_price_alerts WHERE id = :alertId")
    suspend fun deletePriceAlert(alertId: Long)

    // --- NEXORA Solutions: Briefs & Tracking ---
    @Query("SELECT * FROM solutions_briefs ORDER BY createdAt DESC")
    fun observeSolutionsBriefs(): Flow<List<SolutionsBriefEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSolutionsBrief(brief: SolutionsBriefEntity): Long

    @Query("UPDATE solutions_briefs SET status = :status WHERE id = :briefId")
    suspend fun updateBriefStatus(briefId: Long, status: String)

    @Query("UPDATE solutions_briefs SET notes = :notes WHERE id = :briefId")
    suspend fun updateBriefNotes(briefId: Long, notes: String)

    @Query("DELETE FROM solutions_briefs WHERE id = :briefId")
    suspend fun deleteSolutionsBrief(briefId: Long)

    // --- NEXORA Labs: Bookmarks, Notes & Graduation Votes ---
    @Query("SELECT * FROM labs_item_states ORDER BY updatedAt DESC")
    fun observeLabsStates(): Flow<List<LabsItemStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLabsState(state: LabsItemStateEntity)

    // --- NEXORA Academy: Offline & Assessment Progress ---
    @Query("SELECT * FROM academy_progress ORDER BY updatedAt DESC")
    fun observeAcademyProgress(): Flow<List<AcademyProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAcademyProgress(progress: AcademyProgressEntity)
}
