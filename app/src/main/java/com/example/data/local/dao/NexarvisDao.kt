package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.local.entity.NexarvisActivityEntity
import com.example.data.local.entity.NexarvisMemoryEntity
import com.example.data.local.entity.NexarvisTaskEntity
import com.example.data.local.entity.NexarvisWorkflowEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NexarvisDao {

    // --- Memories ---
    @Query("SELECT * FROM nexarvis_memories ORDER BY updatedAt DESC")
    fun observeMemories(): Flow<List<NexarvisMemoryEntity>>

    @Query("SELECT * FROM nexarvis_memories WHERE enabled = 1 ORDER BY updatedAt DESC")
    suspend fun getEnabledMemoriesOnce(): List<NexarvisMemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemory(entity: NexarvisMemoryEntity)

    @Query("DELETE FROM nexarvis_memories WHERE id = :id")
    suspend fun deleteMemoryById(id: String)

    @Query("DELETE FROM nexarvis_memories WHERE category = :category")
    suspend fun clearCategory(category: String)

    // --- Tasks ---
    @Query("SELECT * FROM nexarvis_tasks ORDER BY updatedAt DESC LIMIT 100")
    fun observeTasks(): Flow<List<NexarvisTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(entity: NexarvisTaskEntity)

    @Query("DELETE FROM nexarvis_tasks WHERE taskId = :taskId")
    suspend fun deleteTask(taskId: String)

    // --- Workflows ---
    @Query("SELECT * FROM nexarvis_workflows ORDER BY name ASC")
    fun observeWorkflows(): Flow<List<NexarvisWorkflowEntity>>

    @Query("SELECT COUNT(*) FROM nexarvis_workflows")
    suspend fun countWorkflows(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkflow(entity: NexarvisWorkflowEntity)

    @Query("DELETE FROM nexarvis_workflows WHERE workflowId = :workflowId")
    suspend fun deleteWorkflow(workflowId: String)

    // --- Activity Audit Trail ---
    @Query("SELECT * FROM nexarvis_activity_log ORDER BY timestampMs DESC LIMIT 200")
    fun observeActivity(): Flow<List<NexarvisActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(entity: NexarvisActivityEntity): Long

    @Query("DELETE FROM nexarvis_activity_log")
    suspend fun clearActivity()
}
