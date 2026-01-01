package com.healthalerts.app.data.local.dao

import androidx.room.*
import com.healthalerts.app.data.local.entity.HealthProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthProfileDao {

    @Query("SELECT * FROM health_profiles WHERE id = :id")
    fun observeProfile(id: String = "default"): Flow<HealthProfileEntity?>

    @Query("SELECT * FROM health_profiles WHERE id = :id")
    suspend fun getProfile(id: String = "default"): HealthProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: HealthProfileEntity)

    @Update
    suspend fun updateProfile(profile: HealthProfileEntity)

    @Query("DELETE FROM health_profiles WHERE id = :id")
    suspend fun deleteProfile(id: String = "default")

    @Query("DELETE FROM health_profiles")
    suspend fun deleteAll()
}
