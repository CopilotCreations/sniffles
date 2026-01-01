package com.healthalerts.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.healthalerts.app.domain.model.HealthProfile
import com.healthalerts.app.domain.model.HealthSensitivity

@Entity(tableName = "health_profiles")
data class HealthProfileEntity(
    @PrimaryKey
    val id: String = "default",
    val sensitivities: String,  // JSON array of HealthSensitivity
    val customTriggers: String, // JSON array of strings
    val hasConsented: Boolean,
    val consentTimestamp: Long?,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): HealthProfile {
        val gson = Gson()
        val sensitivityList: List<String> = gson.fromJson(
            sensitivities,
            object : TypeToken<List<String>>() {}.type
        )
        val triggerList: List<String> = gson.fromJson(
            customTriggers,
            object : TypeToken<List<String>>() {}.type
        )

        return HealthProfile(
            id = id,
            sensitivities = sensitivityList.mapNotNull { name ->
                try {
                    HealthSensitivity.valueOf(name)
                } catch (e: Exception) {
                    null
                }
            }.toSet(),
            customTriggers = triggerList,
            hasConsented = hasConsented,
            consentTimestamp = consentTimestamp,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }

    companion object {
        fun fromDomain(profile: HealthProfile): HealthProfileEntity {
            val gson = Gson()
            return HealthProfileEntity(
                id = profile.id,
                sensitivities = gson.toJson(profile.sensitivities.map { it.name }),
                customTriggers = gson.toJson(profile.customTriggers),
                hasConsented = profile.hasConsented,
                consentTimestamp = profile.consentTimestamp,
                createdAt = profile.createdAt,
                updatedAt = profile.updatedAt
            )
        }
    }
}

class Converters {
    @TypeConverter
    fun fromStringList(value: String): List<String> {
        return Gson().fromJson(value, object : TypeToken<List<String>>() {}.type)
    }

    @TypeConverter
    fun toStringList(list: List<String>): String {
        return Gson().toJson(list)
    }
}
