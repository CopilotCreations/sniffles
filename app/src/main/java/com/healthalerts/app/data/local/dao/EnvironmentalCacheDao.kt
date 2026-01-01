package com.healthalerts.app.data.local.dao

import androidx.room.*
import com.healthalerts.app.data.local.entity.EnvironmentalCacheEntity

@Dao
interface EnvironmentalCacheDao {

    @Query("SELECT * FROM environmental_cache WHERE id = :id")
    suspend fun getCachedData(id: String = "current"): EnvironmentalCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: EnvironmentalCacheEntity)

    @Query("DELETE FROM environmental_cache")
    suspend fun clearCache()

    @Query("DELETE FROM environmental_cache WHERE timestamp < :olderThan")
    suspend fun clearOldCache(olderThan: Long)
}
