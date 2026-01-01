package com.healthalerts.app.data.repository

import com.healthalerts.app.data.local.dao.HealthProfileDao
import com.healthalerts.app.data.local.datastore.UserPreferencesDataStore
import com.healthalerts.app.data.local.entity.HealthProfileEntity
import com.healthalerts.app.domain.model.HealthProfile
import com.healthalerts.app.domain.repository.HealthProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthProfileRepositoryImpl @Inject constructor(
    private val healthProfileDao: HealthProfileDao,
    private val preferencesDataStore: UserPreferencesDataStore
) : HealthProfileRepository {

    override fun observeHealthProfile(): Flow<HealthProfile> {
        return healthProfileDao.observeProfile().map { entity ->
            entity?.toDomain() ?: HealthProfile()
        }
    }

    override suspend fun getHealthProfile(): HealthProfile {
        return healthProfileDao.getProfile()?.toDomain() ?: HealthProfile()
    }

    override suspend fun saveHealthProfile(profile: HealthProfile) {
        healthProfileDao.insertProfile(HealthProfileEntity.fromDomain(profile))
    }

    override suspend fun hasCompletedOnboarding(): Boolean {
        return preferencesDataStore.isOnboardingComplete()
    }

    override suspend fun setOnboardingComplete() {
        preferencesDataStore.setOnboardingComplete(true)
    }

    override suspend fun deleteAllData() {
        healthProfileDao.deleteAll()
    }
}
