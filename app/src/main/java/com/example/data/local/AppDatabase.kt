package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AdminDao
import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.FlashcardDao
import com.example.data.local.dao.LearningPathDao
import com.example.data.local.dao.MessageDao
import com.example.data.local.dao.NexarvisDao
import com.example.data.local.dao.NexoraPlatformDao
import com.example.data.local.dao.QuizDao
import com.example.data.local.dao.StudyMaterialDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.AcademyProgressEntity
import com.example.data.local.entity.CachedStudyMaterialEntity
import com.example.data.local.entity.ChatConversationEntity
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.FlashcardDeckEntity
import com.example.data.local.entity.LabsItemStateEntity
import com.example.data.local.entity.LearningPathEntity
import com.example.data.local.entity.NexarvisActivityEntity
import com.example.data.local.entity.NexarvisMemoryEntity
import com.example.data.local.entity.NexarvisTaskEntity
import com.example.data.local.entity.NexarvisWorkflowEntity
import com.example.data.local.entity.PrismPortfolioHoldingEntity
import com.example.data.local.entity.PrismPriceAlertEntity
import com.example.data.local.entity.PrismTrackedWalletEntity
import com.example.data.local.entity.PrismWatchlistEntity
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.SolutionsBriefEntity
import com.example.data.local.entity.SystemLogEntity
import com.example.data.local.entity.UsageStatEntity
import com.example.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ChatConversationEntity::class,
        ChatMessageEntity::class,
        SystemLogEntity::class,
        UsageStatEntity::class,
        QuizEntity::class,
        LearningPathEntity::class,
        CachedStudyMaterialEntity::class,
        FlashcardDeckEntity::class,
        PrismWatchlistEntity::class,
        PrismPortfolioHoldingEntity::class,
        PrismTrackedWalletEntity::class,
        PrismPriceAlertEntity::class,
        SolutionsBriefEntity::class,
        LabsItemStateEntity::class,
        AcademyProgressEntity::class,
        NexarvisMemoryEntity::class,
        NexarvisTaskEntity::class,
        NexarvisWorkflowEntity::class,
        NexarvisActivityEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun adminDao(): AdminDao
    abstract fun quizDao(): QuizDao
    abstract fun learningPathDao(): LearningPathDao
    abstract fun studyMaterialDao(): StudyMaterialDao
    abstract fun flashcardDao(): FlashcardDao
    abstract fun nexoraPlatformDao(): NexoraPlatformDao
    abstract fun nexarvisDao(): NexarvisDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Non-destructive migration from v7 -> v8.
         * Preserves all existing user accounts (PBKDF2 hashes), chats, flashcards, credits,
         * and platform division data while creating the NEXARVIS memory, task, workflow, and activity tables.
         */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nexarvis_memories` (
                        `id` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `usedByToolsCsv` TEXT NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `syncVersion` INTEGER NOT NULL,
                        `deviceOrigin` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nexarvis_tasks` (
                        `taskId` TEXT NOT NULL,
                        `request` TEXT NOT NULL,
                        `planSummary` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `currentStepIndex` INTEGER NOT NULL,
                        `stepsSummary` TEXT NOT NULL,
                        `approvalRequired` INTEGER NOT NULL,
                        `approvalReason` TEXT,
                        `approved` INTEGER NOT NULL,
                        `resultSummary` TEXT NOT NULL,
                        `error` TEXT,
                        `navigateToRoute` TEXT,
                        `idempotencyKey` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`taskId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nexarvis_workflows` (
                        `workflowId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `triggerLabel` TEXT NOT NULL,
                        `stepsPayload` TEXT NOT NULL,
                        `requiresApproval` INTEGER NOT NULL,
                        `lastRunStatus` TEXT NOT NULL,
                        `lastRunAt` INTEGER NOT NULL,
                        `runCount` INTEGER NOT NULL,
                        PRIMARY KEY(`workflowId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nexarvis_activity_log` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `timestampMs` INTEGER NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `toolId` TEXT NOT NULL,
                        `summary` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `deviceOrigin` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexora_ai_database"
                )
                    .addMigrations(MIGRATION_7_8)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
