package com.healthalerts.app.di

import android.content.Context
import androidx.room.Room
import com.healthalerts.app.data.local.HealthAlertsDatabase
import com.healthalerts.app.data.local.dao.EnvironmentalCacheDao
import com.healthalerts.app.data.local.dao.HealthAlertDao
import com.healthalerts.app.data.local.dao.HealthProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): HealthAlertsDatabase {
        return Room.databaseBuilder(
            context,
            HealthAlertsDatabase::class.java,
            HealthAlertsDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideHealthProfileDao(database: HealthAlertsDatabase): HealthProfileDao {
        return database.healthProfileDao()
    }

    @Provides
    @Singleton
    fun provideHealthAlertDao(database: HealthAlertsDatabase): HealthAlertDao {
        return database.healthAlertDao()
    }

    @Provides
    @Singleton
    fun provideEnvironmentalCacheDao(database: HealthAlertsDatabase): EnvironmentalCacheDao {
        return database.environmentalCacheDao()
    }
}
