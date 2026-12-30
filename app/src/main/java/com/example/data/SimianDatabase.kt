package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        GameRatingEntity::class,
        MatchRecordEntity::class,
        DailyActivityEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SimianDatabase : RoomDatabase() {
    abstract fun simianDao(): SimianDao

    companion object {
        @Volatile
        private var INSTANCE: SimianDatabase? = null

        fun getInstance(context: Context): SimianDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SimianDatabase::class.java,
                    "simian_offline_db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
