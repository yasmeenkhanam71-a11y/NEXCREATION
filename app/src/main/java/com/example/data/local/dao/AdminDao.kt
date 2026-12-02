package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.SystemLogEntity
import com.example.data.local.entity.UsageStatEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminDao {
    @Query("SELECT * FROM system_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllLogs(): Flow<List<SystemLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SystemLogEntity): Long

    @Query("DELETE FROM system_logs")
    suspend fun clearAllLogs()

    @Query("SELECT * FROM usage_stats ORDER BY timestamp DESC LIMIT 500")
    fun getAllUsageStats(): Flow<List<UsageStatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsageStat(stat: UsageStatEntity): Long

    @Query("SELECT COUNT(*) FROM usage_stats")
    fun getTotalRequestCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM usage_stats WHERE isSuccess = 1")
    fun getSuccessfulRequestCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM usage_stats WHERE isSuccess = 0")
    fun getFailedRequestCount(): Flow<Int>
}
