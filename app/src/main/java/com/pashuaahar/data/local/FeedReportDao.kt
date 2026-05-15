package com.pashuaahar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedReportDao {
    @Query("SELECT * FROM feed_reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<FeedReportEntity>>

    @Query("SELECT * FROM feed_reports WHERE synced = 0 ORDER BY createdAt ASC")
    suspend fun unsyncedReports(): List<FeedReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: FeedReportEntity): Long

    @Query("UPDATE feed_reports SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("DELETE FROM feed_reports WHERE id = :id")
    suspend fun delete(id: Long)
}
