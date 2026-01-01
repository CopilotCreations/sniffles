package com.healthalerts.app.di

import com.healthalerts.app.data.repository.*
import com.healthalerts.app.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHealthProfileRepository(
        impl: HealthProfileRepositoryImpl
    ): HealthProfileRepository

    @Binds
    @Singleton
    abstract fun bindEnvironmentalRepository(
        impl: EnvironmentalRepositoryImpl
    ): EnvironmentalRepository

    @Binds
    @Singleton
    abstract fun bindAlertRepository(
        impl: AlertRepositoryImpl
    ): AlertRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepositoryImpl
    ): LocationRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
