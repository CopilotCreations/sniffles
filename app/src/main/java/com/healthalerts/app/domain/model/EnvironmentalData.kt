package com.healthalerts.app.domain.model

/**
 * Aggregated environmental data from all sources.
 * Used as input to the risk engine.
 */
data class EnvironmentalData(
    val airQuality: AirQualityData?,
    val pollen: PollenData?,
    val weather: WeatherData?,
    val uvIndex: UVIndexData?,
    val location: UserLocation,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromCache: Boolean = false
) {
    fun isStale(maxAgeMinutes: Int = 60): Boolean {
        val ageMillis = System.currentTimeMillis() - timestamp
        return ageMillis > maxAgeMinutes * 60 * 1000
    }

    fun hasAnyData(): Boolean =
        airQuality != null || pollen != null || weather != null || uvIndex != null
}

/**
 * User location with privacy-friendly fuzzing support.
 */
data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val isFuzzed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    companion object {
        private const val FUZZING_OFFSET_METERS = 1000.0
        private const val METERS_PER_DEGREE_LAT = 111320.0

        fun fuzz(original: UserLocation): UserLocation {
            val latOffset = (Math.random() - 0.5) * 2 * FUZZING_OFFSET_METERS / METERS_PER_DEGREE_LAT
            val lonOffset = (Math.random() - 0.5) * 2 * FUZZING_OFFSET_METERS / 
                (METERS_PER_DEGREE_LAT * kotlin.math.cos(Math.toRadians(original.latitude)))
            
            return UserLocation(
                latitude = original.latitude + latOffset,
                longitude = original.longitude + lonOffset,
                accuracy = FUZZING_OFFSET_METERS.toFloat(),
                isFuzzed = true,
                timestamp = original.timestamp
            )
        }
    }
}

/**
 * User's current context for risk assessment.
 */
data class UserContext(
    val location: UserLocation,
    val movementState: MovementState = MovementState.UNKNOWN,
    val likelyIndoors: Boolean? = null,
    val timeOfDay: TimeOfDay = TimeOfDay.fromCurrentTime(),
    val timestamp: Long = System.currentTimeMillis()
)

enum class MovementState {
    STATIONARY,
    WALKING,
    RUNNING,
    CYCLING,
    IN_VEHICLE,
    UNKNOWN
}

enum class TimeOfDay {
    MORNING,      // 6am - 12pm
    AFTERNOON,    // 12pm - 6pm
    EVENING,      // 6pm - 9pm
    NIGHT;        // 9pm - 6am

    companion object {
        fun fromCurrentTime(): TimeOfDay {
            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            return when (hour) {
                in 6..11 -> MORNING
                in 12..17 -> AFTERNOON
                in 18..20 -> EVENING
                else -> NIGHT
            }
        }
    }
}
