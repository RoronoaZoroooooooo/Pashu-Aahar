package com.pashuaahar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FeedReportEntity::class, FarmerProfileEntity::class], version = 2, exportSchema = true)
abstract class PashuAaharDatabase : RoomDatabase() {
    abstract fun feedReportDao(): FeedReportDao
    abstract fun farmerProfileDao(): FarmerProfileDao

    companion object {
        @Volatile private var instance: PashuAaharDatabase? = null

        fun getDatabase(context: Context): PashuAaharDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PashuAaharDatabase::class.java,
                    "pashu_aahar.db"
                ).fallbackToDestructiveMigration(true).build().also { instance = it }
            }
    }
}
