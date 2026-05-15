package com.pashuaahar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmerProfileDao {
    @Query("SELECT * FROM farmer_profile WHERE uid = :uid LIMIT 1")
    fun observeProfile(uid: String): Flow<FarmerProfileEntity?>

    @Query("SELECT * FROM farmer_profile WHERE uid = :uid LIMIT 1")
    suspend fun getProfile(uid: String): FarmerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: FarmerProfileEntity)

    @Query("DELETE FROM farmer_profile WHERE uid = :uid")
    suspend fun delete(uid: String)
}
