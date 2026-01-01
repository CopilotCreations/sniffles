package com.healthalerts.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.healthalerts.app.data.local.dao.EnvironmentalCacheDao
import com.healthalerts.app.data.local.dao.HealthAlertDao
import com.healthalerts.app.data.local.dao.HealthProfileDao
import com.healthalerts.app.data.local.entity.Converters
import com.healthalerts.app.data.local.entity.EnvironmentalCacheEntity
import com.healthalerts.app.data.local.entity.HealthAlertEntity
import com.healthalerts.app.data.local.entity.HealthProfileEntity

@Database(
    entities = [
        HealthProfileEntity::class,
        HealthAlertEntity::class,
        EnvironmentalCacheEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class HealthAlertsDatabase : RoomDatabase() {
    
    abstract fun healthProfileDao(): HealthProfileDao
    abstract fun healthAlertDao(): HealthAlertDao
    abstract fun environmentalCacheDao(): EnvironmentalCacheDao

    companion object {
        const val DATABASE_NAME = "health_alerts_db"
    }
}
