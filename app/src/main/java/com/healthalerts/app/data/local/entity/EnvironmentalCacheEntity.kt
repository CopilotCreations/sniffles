package com.healthalerts.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.healthalerts.app.domain.model.*

@Entity(tableName = "environmental_cache")
data class EnvironmentalCacheEntity(
    @PrimaryKey
    val id: String = "current",
    val latitude: Double,
    val longitude: Double,
    
    // Air Quality
    val aqi: Int?,
    val pm25: Float?,
    val pm10: Float?,
    val ozone: Float?,
    val nitrogenDioxide: Float?,
    
    // Pollen
    val treePollen: Float?,
    val grassPollen: Float?,
    val weedPollen: Float?,
    
    // Weather
    val temperature: Float?,
    val humidity: Float?,
    val heatIndex: Float?,
    val pressure: Float?,
    val pressureChange: Float?,
    
    // UV
    val uvIndex: Float?,
    
    val timestamp: Long,
    val isFromCache: Boolean = true
) {
    fun toDomain(): EnvironmentalData {
        val airQuality = if (aqi != null && pm25 != null && pm10 != null && ozone != null && nitrogenDioxide != null) {
            AirQualityData(
                aqi = aqi,
                pm25 = pm25,
                pm10 = pm10,
                ozone = ozone,
                nitrogenDioxide = nitrogenDioxide,
                timestamp = timestamp
            )
        } else null

        val pollen = if (treePollen != null && grassPollen != null && weedPollen != null) {
            PollenData(
                treePollen = treePollen,
                grassPollen = grassPollen,
                weedPollen = weedPollen,
                timestamp = timestamp
            )
        } else null

        val weather = if (temperature != null && humidity != null && heatIndex != null && pressure != null) {
            WeatherData(
                temperature = temperature,
                humidity = humidity,
                heatIndex = heatIndex,
                pressure = pressure,
                pressureChange = pressureChange,
                timestamp = timestamp
            )
        } else null

        val uv = if (uvIndex != null) {
            UVIndexData(
                uvIndex = uvIndex,
                timestamp = timestamp
            )
        } else null

        return EnvironmentalData(
            airQuality = airQuality,
            pollen = pollen,
            weather = weather,
            uvIndex = uv,
            location = UserLocation(latitude, longitude),
            timestamp = timestamp,
            isFromCache = isFromCache
        )
    }

    companion object {
        fun fromDomain(data: EnvironmentalData): EnvironmentalCacheEntity {
            return EnvironmentalCacheEntity(
                latitude = data.location.latitude,
                longitude = data.location.longitude,
                aqi = data.airQuality?.aqi,
                pm25 = data.airQuality?.pm25,
                pm10 = data.airQuality?.pm10,
                ozone = data.airQuality?.ozone,
                nitrogenDioxide = data.airQuality?.nitrogenDioxide,
                treePollen = data.pollen?.treePollen,
                grassPollen = data.pollen?.grassPollen,
                weedPollen = data.pollen?.weedPollen,
                temperature = data.weather?.temperature,
                humidity = data.weather?.humidity,
                heatIndex = data.weather?.heatIndex,
                pressure = data.weather?.pressure,
                pressureChange = data.weather?.pressureChange,
                uvIndex = data.uvIndex?.uvIndex,
                timestamp = data.timestamp,
                isFromCache = true
            )
        }
    }
}
