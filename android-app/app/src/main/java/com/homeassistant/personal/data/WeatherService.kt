package com.homeassistant.personal.data

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class WeatherService(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun fetch5DayWeather(latitude: Double, longitude: Double): Result<WeatherData> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = buildString {
                    append("https://api.open-meteo.com/v1/forecast")
                    append("?latitude=$latitude&longitude=$longitude")
                    append("&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m")
                    append("&hourly=temperature_2m,weather_code,precipitation")
                    append("&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,uv_index_max")
                    append("&forecast_days=5&timezone=auto")
                }

                val request = Request.Builder().url(url).get().build()
                val jsonBody = client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) error("Météo HTTP ${response.code}")
                    response.body?.string() ?: error("Réponse météo vide")
                }

                val root = JSONObject(jsonBody)
                val current = root.getJSONObject("current")
                val hourlyObj = root.getJSONObject("hourly")
                val dailyObj = root.getJSONObject("daily")

                val currentTemp = current.optDouble("temperature_2m", 10.0).roundToInt()
                val feelsLike = current.optDouble("apparent_temperature", currentTemp.toDouble()).roundToInt()
                val humidity = current.optInt("relative_humidity_2m", 60)
                val wind = current.optDouble("wind_speed_10m", 10.0).roundToInt()
                val currentCode = current.optInt("weather_code", 0)

                val dailyDates = dailyObj.getJSONArray("time")
                val dailyCodes = dailyObj.getJSONArray("weather_code")
                val dailyMax = dailyObj.getJSONArray("temperature_2m_max")
                val dailyMin = dailyObj.getJSONArray("temperature_2m_min")
                val dailyPrecip = dailyObj.getJSONArray("precipitation_sum")
                val dailyUv = dailyObj.optJSONArray("uv_index_max")

                val dailyList = mutableListOf<DailyForecast>()
                val count = minOf(5, dailyDates.length())
                for (i in 0 until count) {
                    val dateStr = dailyDates.getString(i)
                    val date = LocalDate.parse(dateStr)
                    val label = if (i == 0) {
                        "Auj."
                    } else {
                        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.FRENCH)
                            .replaceFirstChar { it.uppercase(Locale.FRENCH) }
                    }
                    val code = dailyCodes.optInt(i, 0)
                    dailyList.add(
                        DailyForecast(
                            dayLabel = label,
                            weatherCode = code,
                            conditionLabel = wmoCodeToFrench(code),
                            minTempC = dailyMin.optDouble(i, 5.0).roundToInt(),
                            maxTempC = dailyMax.optDouble(i, 15.0).roundToInt(),
                            precipMm = dailyPrecip.optDouble(i, 0.0)
                        )
                    )
                }

                // Extract next 8 hourly slots starting from current hour
                val hourlyTimes = hourlyObj.getJSONArray("time")
                val hourlyTemps = hourlyObj.getJSONArray("temperature_2m")
                val hourlyCodes = hourlyObj.getJSONArray("weather_code")
                val hourlyPrecips = hourlyObj.getJSONArray("precipitation")

                val nowHour = LocalTime.now().hour
                val startIdx = nowHour.coerceIn(0, maxOf(0, hourlyTimes.length() - 8))
                val hourlyList = mutableListOf<HourlyForecast>()
                for (idx in startIdx until minOf(startIdx + 8, hourlyTimes.length())) {
                    val timeIso = hourlyTimes.getString(idx) // e.g. 2026-12-06T15:00
                    val hourPart = timeIso.substringAfter("T").substringBefore(":")
                    val label = if (idx == startIdx) "Maint." else "${hourPart}h"
                    hourlyList.add(
                        HourlyForecast(
                            hourLabel = label,
                            tempC = hourlyTemps.optDouble(idx, currentTemp.toDouble()).roundToInt(),
                            weatherCode = hourlyCodes.optInt(idx, currentCode),
                            precipMm = hourlyPrecips.optDouble(idx, 0.0)
                        )
                    )
                }

                val cityName = resolveCityName(latitude, longitude)
                val timeNow = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

                WeatherData(
                    locationName = cityName,
                    currentTempC = currentTemp,
                    feelsLikeC = feelsLike,
                    conditionLabel = wmoCodeToFrench(currentCode),
                    weatherCode = currentCode,
                    highTempC = dailyList.firstOrNull()?.maxTempC ?: currentTemp,
                    lowTempC = dailyList.firstOrNull()?.minTempC ?: currentTemp,
                    windKmh = wind,
                    humidityPct = humidity,
                    uvIndex = dailyUv?.optDouble(0, 1.0)?.roundToInt() ?: 1,
                    hourly = hourlyList,
                    daily5Days = dailyList,
                    isLiveLocation = true,
                    lastUpdated = "Mis à jour à $timeNow"
                )
            }
        }

    @Suppress("DEPRECATION")
    private fun resolveCityName(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.FRENCH)
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val addr = addresses?.firstOrNull()
            addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: "Ma position"
        } catch (_: Exception) {
            String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
        }
    }

    companion object {
        fun wmoCodeToFrench(code: Int): String = when (code) {
            0 -> "Ensoleillé"
            1 -> "Peu nuageux"
            2 -> "Partiellement nuageux"
            3 -> "Couvert"
            45, 48 -> "Brouillard"
            51, 53, 55 -> "Bruine"
            61, 63 -> "Pluie"
            65 -> "Forte pluie"
            71, 73, 75, 77 -> "Neige"
            80, 81, 82 -> "Averses"
            95, 96, 99 -> "Orage"
            else -> "Variable"
        }
    }
}
