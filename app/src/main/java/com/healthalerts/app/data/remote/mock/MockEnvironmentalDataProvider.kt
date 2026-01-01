package com.healthalerts.app.data.remote.mock

import com.healthalerts.app.domain.model.*
import kotlin.math.sin
import kotlin.random.Random

/**
 * Mock data provider for development and testing.
 * Generates realistic environmental data based on location and time.
 */
object MockEnvironmentalDataProvider {

    /**
     * Generate mock environmental data for a location.
     * Values vary based on time of day and include some randomness.
     */
    fun generateEnvironmentalData(location: UserLocation): EnvironmentalData {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        
        return EnvironmentalData(
            airQuality = generateAirQuality(hour, location),
            pollen = generatePollenData(hour),
            weather = generateWeatherData(hour),
            uvIndex = generateUVIndex(hour),
            location = location,
            timestamp = System.currentTimeMillis(),
            isFromCache = false
        )
    }

    private fun generateAirQuality(hour: Int, location: UserLocation): AirQualityData {
        // AQI tends to be higher during rush hours (7-9am, 5-7pm)
        val rushHourMultiplier = when (hour) {
            in 7..9 -> 1.3f
            in 17..19 -> 1.4f
            else -> 1.0f
        }

        // Base values with some location-based variation
        val locationSeed = ((location.latitude + location.longitude) * 1000).toInt()
        val random = Random(locationSeed + hour)

        val baseAqi = (40 + random.nextInt(60)) * rushHourMultiplier
        val basePm25 = (8f + random.nextFloat() * 25f) * rushHourMultiplier
        val basePm10 = (15f + random.nextFloat() * 40f) * rushHourMultiplier

        return AirQualityData(
            aqi = baseAqi.toInt().coerceIn(0, 300),
            pm25 = basePm25.coerceIn(0f, 200f),
            pm10 = basePm10.coerceIn(0f, 300f),
            ozone = (20f + random.nextFloat() * 40f).coerceIn(0f, 150f),
            nitrogenDioxide = (10f + random.nextFloat() * 30f).coerceIn(0f, 100f),
            sulfurDioxide = (5f + random.nextFloat() * 15f).coerceIn(0f, 50f),
            carbonMonoxide = (0.3f + random.nextFloat() * 0.7f).coerceIn(0f, 5f),
            timestamp = System.currentTimeMillis()
        )
    }

    private fun generatePollenData(hour: Int): PollenData {
        // Pollen tends to be higher in morning and late afternoon
        val timeMultiplier = when (hour) {
            in 5..10 -> 1.4f
            in 16..19 -> 1.2f
            in 22..23, in 0..4 -> 0.5f
            else -> 1.0f
        }

        // Seasonal variation (simplified - assume spring/summer)
        val month = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH)
        val seasonalMultiplier = when (month) {
            in 3..5 -> 1.5f   // Spring - high pollen
            in 6..8 -> 1.2f   // Summer - moderate
            in 9..10 -> 0.8f  // Fall - lower
            else -> 0.4f      // Winter - low
        }

        val random = Random(hour)
        val baseTree = (2f + random.nextFloat() * 6f) * timeMultiplier * seasonalMultiplier
        val baseGrass = (1f + random.nextFloat() * 5f) * timeMultiplier * seasonalMultiplier
        val baseWeed = (1f + random.nextFloat() * 4f) * timeMultiplier * seasonalMultiplier

        return PollenData(
            treePollen = baseTree.coerceIn(0f, 12f),
            grassPollen = baseGrass.coerceIn(0f, 12f),
            weedPollen = baseWeed.coerceIn(0f, 12f),
            moldSpores = (2f + random.nextFloat() * 4f).coerceIn(0f, 12f),
            dominantPollen = when {
                baseTree > baseGrass && baseTree > baseWeed -> "Oak"
                baseGrass > baseWeed -> "Bermuda Grass"
                else -> "Ragweed"
            },
            timestamp = System.currentTimeMillis()
        )
    }

    private fun generateWeatherData(hour: Int): WeatherData {
        // Temperature follows a daily cycle
        val dayProgress = (hour - 6).coerceIn(0, 12).toFloat() / 12f
        val tempCycle = sin(dayProgress * Math.PI).toFloat()

        val random = Random(hour)
        val baseTemp = 18f + random.nextFloat() * 12f  // 18-30°C base
        val temperature = baseTemp + (tempCycle * 8f)   // +/- 8°C daily swing

        // Humidity inversely related to temperature
        val humidity = (70f - (temperature - 20f) * 1.5f + random.nextFloat() * 20f).coerceIn(30f, 95f)

        // Heat index calculation (simplified)
        val heatIndex = if (temperature > 27f && humidity > 40f) {
            temperature + ((humidity - 40f) * 0.1f)
        } else {
            temperature
        }

        // Pressure with some variation
        val basePressure = 1013f + random.nextFloat() * 20f - 10f
        val pressureChange = (random.nextFloat() * 8f - 4f)  // -4 to +4 hPa

        return WeatherData(
            temperature = temperature,
            humidity = humidity,
            heatIndex = heatIndex,
            pressure = basePressure,
            pressureChange = pressureChange,
            windSpeed = (2f + random.nextFloat() * 8f),
            visibility = (8f + random.nextFloat() * 12f),
            description = when {
                humidity > 80f -> "Humid"
                temperature > 30f -> "Hot"
                temperature < 15f -> "Cool"
                else -> "Pleasant"
            },
            timestamp = System.currentTimeMillis()
        )
    }

    private fun generateUVIndex(hour: Int): UVIndexData {
        // UV follows solar cycle - peaks at noon
        val solarAngle = ((hour - 6).coerceIn(0, 12).toFloat() / 6f - 1f).let { 1f - it * it }
        val baseUV = if (hour in 6..18) {
            solarAngle * 10f  // Peak UV around 10
        } else {
            0f
        }

        val random = Random(hour)
        val uvIndex = (baseUV + random.nextFloat() * 2f).coerceIn(0f, 12f)

        val calendar = java.util.Calendar.getInstance()
        val today = calendar.timeInMillis
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 6)
        calendar.set(java.util.Calendar.MINUTE, 30)
        val sunrise = calendar.timeInMillis
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 19)
        calendar.set(java.util.Calendar.MINUTE, 30)
        val sunset = calendar.timeInMillis
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 12)
        calendar.set(java.util.Calendar.MINUTE, 30)
        val peakTime = calendar.timeInMillis

        return UVIndexData(
            uvIndex = uvIndex,
            uvIndexMax = (uvIndex * 1.2f).coerceAtMost(12f),
            sunriseTime = sunrise,
            sunsetTime = sunset,
            peakUVTime = peakTime,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Generate mock data for specific scenarios (useful for testing).
     */
    fun generateHighRiskData(location: UserLocation): EnvironmentalData {
        return EnvironmentalData(
            airQuality = AirQualityData(
                aqi = 175,
                pm25 = 88f,
                pm10 = 120f,
                ozone = 75f,
                nitrogenDioxide = 55f,
                timestamp = System.currentTimeMillis()
            ),
            pollen = PollenData(
                treePollen = 9.5f,
                grassPollen = 8.2f,
                weedPollen = 7.0f,
                dominantPollen = "Oak",
                timestamp = System.currentTimeMillis()
            ),
            weather = WeatherData(
                temperature = 35f,
                humidity = 75f,
                heatIndex = 42f,
                pressure = 1008f,
                pressureChange = -6f,
                timestamp = System.currentTimeMillis()
            ),
            uvIndex = UVIndexData(
                uvIndex = 10.5f,
                uvIndexMax = 11f,
                timestamp = System.currentTimeMillis()
            ),
            location = location,
            timestamp = System.currentTimeMillis(),
            isFromCache = false
        )
    }

    fun generateLowRiskData(location: UserLocation): EnvironmentalData {
        return EnvironmentalData(
            airQuality = AirQualityData(
                aqi = 35,
                pm25 = 8f,
                pm10 = 15f,
                ozone = 25f,
                nitrogenDioxide = 12f,
                timestamp = System.currentTimeMillis()
            ),
            pollen = PollenData(
                treePollen = 1.5f,
                grassPollen = 2.0f,
                weedPollen = 1.0f,
                timestamp = System.currentTimeMillis()
            ),
            weather = WeatherData(
                temperature = 22f,
                humidity = 55f,
                heatIndex = 22f,
                pressure = 1015f,
                pressureChange = 1f,
                timestamp = System.currentTimeMillis()
            ),
            uvIndex = UVIndexData(
                uvIndex = 3.5f,
                uvIndexMax = 5f,
                timestamp = System.currentTimeMillis()
            ),
            location = location,
            timestamp = System.currentTimeMillis(),
            isFromCache = false
        )
    }
}
