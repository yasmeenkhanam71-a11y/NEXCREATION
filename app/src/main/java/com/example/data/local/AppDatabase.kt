package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.AdminDao
import com.example.data.local.dao.ChatDao
import com.example.data.local.dao.FlashcardDao
import com.example.data.local.dao.LearningPathDao
import com.example.data.local.dao.MessageDao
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
        AcademyProgressEntity::class
    ],
    version = 7,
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

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexora_ai_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
