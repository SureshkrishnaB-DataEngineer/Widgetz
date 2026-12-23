package com.widgetz.core.network

import com.widgetz.core.model.DailyForecast
import com.widgetz.core.model.HourlyForecast
import com.widgetz.core.model.WeatherForecast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

interface WeatherDataSource {
    suspend fun fetchByCity(city: String): Result<WeatherForecast>
    suspend fun fetchByCoordinates(latitude: Double, longitude: Double, displayName: String? = null): Result<WeatherForecast>
}

@Serializable
private data class GeocodingResponse(val results: List<GeocodingResult> = emptyList())

@Serializable
private data class GeocodingResult(
    val name: String,
    val country: String? = null,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
private data class OpenMeteoResponse(
    val current: CurrentBlock? = null,
    val hourly: HourlyBlock? = null,
    val daily: DailyBlock? = null,
)

@Serializable
private data class CurrentBlock(
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("is_day") val isDay: Int = 1,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: Int? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: Double? = null,
)

@Serializable
private data class HourlyBlock(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m") val temperature2m: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList(),
)

@Serializable
private data class DailyBlock(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m_min") val minTemp: List<Double> = emptyList(),
    @SerialName("temperature_2m_max") val maxTemp: List<Double> = emptyList(),
    @SerialName("weather_code") val weatherCode: List<Int> = emptyList(),
)

/**
 * Zero-cost weather provider powered by Open-Meteo (no API key required for non-commercial use).
 * See DEC-003 in DECISION_LOG.md before enabling commercial/monetized distribution.
 */
class OpenMeteoWeatherDataSource(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build(),
) : WeatherDataSource {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun fetchByCity(city: String): Result<WeatherForecast> = withContext(Dispatchers.IO) {
        runCatching {
            val cleaned = city.trim()
            require(cleaned.isNotEmpty()) { "Please enter a city name." }
            val encoded = URLEncoder.encode(cleaned, Charsets.UTF_8.name())
            val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json"
            val geoBody = executeGet(geoUrl)
            val geo = json.decodeFromString<GeocodingResponse>(geoBody)
            val first = geo.results.firstOrNull() ?: error("City \"$cleaned\" not found.")
            val displayName = listOfNotNull(first.name, first.country).joinToString(", ")
            fetchInternal(first.latitude, first.longitude, displayName, "city:${cleaned.lowercase()}")
        }
    }

    override suspend fun fetchByCoordinates(
        latitude: Double,
        longitude: Double,
        displayName: String?,
    ): Result<WeatherForecast> = withContext(Dispatchers.IO) {
        runCatching {
            val roundedKey = "geo:${"%.2f".format(latitude)},${"%.2f".format(longitude)}"
            fetchInternal(latitude, longitude, displayName ?: "Nearby", roundedKey)
        }
    }

    private fun fetchInternal(lat: Double, lon: Double, displayName: String, key: String): WeatherForecast {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code&forecast_hours=12" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min&forecast_days=5&timezone=auto"
        val body = executeGet(url)
        val parsed = json.decodeFromString<OpenMeteoResponse>(body)
        val current = parsed.current ?: error("Incomplete weather response.")

        val hourlyList = parsed.hourly?.let { h ->
            h.time.indices.take(8).mapNotNull { i ->
                val temp = h.temperature2m.getOrNull(i) ?: return@mapNotNull null
                val code = h.weatherCode.getOrNull(i) ?: current.weatherCode
                HourlyForecast(
                    timeLabel = h.time[i].substringAfter('T', h.time[i]).take(5),
                    tempC = temp,
                    weatherCode = code,
                )
            }
        } ?: emptyList()

        val dailyList = parsed.daily?.let { d ->
            d.time.indices.take(5).mapNotNull { i ->
                val min = d.minTemp.getOrNull(i) ?: return@mapNotNull null
                val max = d.maxTemp.getOrNull(i) ?: return@mapNotNull null
                val code = d.weatherCode.getOrNull(i) ?: current.weatherCode
                DailyForecast(
                    dayLabel = d.time[i].takeLast(5),
                    minTempC = min,
                    maxTempC = max,
                    weatherCode = code,
                )
            }
        } ?: emptyList()

        return WeatherForecast(
            locationKey = key,
            displayName = displayName,
            currentTempC = current.temperature2m,
            weatherCode = current.weatherCode,
            conditionLabel = wmoCodeToLabel(current.weatherCode),
            isDay = current.isDay == 1,
            humidityPercent = current.relativeHumidity2m,
            windKmh = current.windSpeed10m,
            hourly = hourlyList,
            daily = dailyList,
            fetchedAtEpochMs = System.currentTimeMillis(),
            isStale = false,
        )
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "WidgetzAndroidApp/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Weather service error (HTTP ${response.code}).")
            return response.body?.string() ?: error("Empty response from weather service.")
        }
    }

    companion object {
        fun wmoCodeToLabel(code: Int): String = when (code) {
            0 -> "Clear sky"
            1 -> "Mainly clear"
            2 -> "Partly cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55, 56, 57 -> "Drizzle"
            61, 63, 65, 66, 67 -> "Rain"
            71, 73, 75, 77 -> "Snow"
            80, 81, 82 -> "Rain showers"
            85, 86 -> "Snow showers"
            95, 96, 99 -> "Thunderstorm"
            else -> "Cloudy"
        }
    }
}
