package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TestSessionEntity::class, AuditChecklistEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MindLensDatabase : RoomDatabase() {
    abstract fun mindLensDao(): MindLensDao

    companion object {
        @Volatile
        private var INSTANCE: MindLensDatabase? = null

        fun getInstance(context: Context): MindLensDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindLensDatabase::class.java,
                    "mindlens_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
