package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonProgressEntity::class,
        DailyChallengeRecordEntity::class,
        CourseProjectProgressEntity::class,
        AiChatHistoryEntity::class,
        AiGeneratedQuizEntity::class,
        CourseEnrollmentEntity::class,
        DailyActivityEntity::class,
        CertificateRecordEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SmartLifeDatabase : RoomDatabase() {
    abstract fun learningProgressDao(): LearningProgressDao

    companion object {
        @Volatile
        private var INSTANCE: SmartLifeDatabase? = null

        fun getInstance(context: Context): SmartLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartLifeDatabase::class.java,
                    "smart_life_learning.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
