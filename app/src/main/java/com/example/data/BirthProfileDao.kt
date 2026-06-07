package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthProfileDao {
    @Query("SELECT * FROM birth_profiles ORDER BY timestamp DESC")
    fun getAllProfiles(): Flow<List<BirthProfile>>

    @Query("SELECT * FROM birth_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Int): BirthProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: BirthProfile): Long

    @Query("UPDATE birth_profiles SET isPrimary = 0")
    suspend fun clearPrimaryProfiles()

    @Query("UPDATE birth_profiles SET isPrimary = 1 WHERE id = :id")
    suspend fun setPrimaryProfile(id: Int)

    @Delete
    suspend fun deleteProfile(profile: BirthProfile)
}
