package com.weatherclock.vn.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class HourlyForecast(
    val label: String,
    val temperature: Int,
    val weatherCode: Int,
    val rainProbability: Int
)

data class DailyForecast(
    val date: LocalDate,
    val dayLabel: String,
    val dateShort: String,
    val minTemp: Int,
    val maxTemp: Int,
    val weatherCode: Int,
    val rainProbability: Int
)

data class WeatherData(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val currentTemp: Int,
    val feelsLike: Int,
    val minTemp: Int,
    val maxTemp: Int,
    val humidity: Int,
    val windSpeedKmh: Double,
    val windDirectionLabel: String,
    val rainProbability: Int,
    val weatherCode: Int,
    val conditionText: String,
    val aqi: Int,
    val sunrise: String,
    val sunset: String,
    val updatedAt: String,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>
)

object WeatherRepository {

    fun wmoDescription(code: Int): String = when (code) {
        0 -> "Trời quang"
        1 -> "Ít mây"
        2 -> "Mây rải rác"
        3 -> "Nhiều mây"
        45, 48 -> "Sương mù"
        51, 53, 55 -> "Mưa phùn"
        56, 57 -> "Mưa phùn lạnh"
        61 -> "Mưa nhẹ"
        63 -> "Mưa vừa"
        65 -> "Mưa to"
        66, 67 -> "Mưa đá nhẹ"
        71, 73, 75, 77 -> "Có tuyết"
        80, 81 -> "Mưa rào nhẹ"
        82 -> "Mưa rào lớn"
        85, 86 -> "Mưa tuyết"
        95 -> "Có giông"
        96, 99 -> "Giông kèm mưa đá"
        else -> "Nhiều mây"
    }

    fun wmoEmoji(code: Int): String = when (code) {
        0 -> "☀️"
        1, 2 -> "⛅"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 61, 80 -> "🌦️"
        63, 65, 81, 82 -> "🌧️"
        95, 96, 99 -> "⛈️"
        else -> "⛅"
    }

    private fun windDirectionVietnamese(degrees: Double): String {
        val normalized = ((degrees % 360) + 360) % 360
        return when {
            normalized < 22.5 || normalized >= 337.5 -> "Hướng Bắc"
            normalized < 67.5 -> "Hướng Đông Bắc"
            normalized < 112.5 -> "Hướng Đông"
            normalized < 157.5 -> "Hướng Đông Nam"
            normalized < 202.5 -> "Hướng Nam"
            normalized < 247.5 -> "Hướng Tây Nam"
            normalized < 292.5 -> "Hướng Tây"
            else -> "Hướng Tây Bắc"
        }
    }

    fun getCachedOrDefault(context: Context): WeatherData {
        val prefs = AppPreferences(context)
        val cached = prefs.cachedWeatherJson
        if (!cached.isNullOrBlank()) {
            runCatching { return parseWeatherJson(cached, prefs.cityName, prefs.latitude, prefs.longitude) }
        }
        return defaultWeather(prefs.cityName, prefs.latitude, prefs.longitude)
    }

    suspend fun fetchLatestWeather(context: Context): WeatherData = withContext(Dispatchers.IO) {
        val prefs = AppPreferences(context)
        val lat = prefs.latitude
        val lon = prefs.longitude
        val city = prefs.cityName

        try {
            val forecastUrl = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,wind_direction_10m" +
                "&hourly=temperature_2m,precipitation_probability,weather_code" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max" +
                "&timezone=Asia%2FHo_Chi_Minh&forecast_days=7"

            val forecastStr = httpGet(forecastUrl)
            val aqiValue = runCatching {
                val aqiUrl = "https://air-quality-api.open-meteo.com/v1/air-quality" +
                    "?latitude=$lat&longitude=$lon&current=us_aqi&timezone=Asia%2FHo_Chi_Minh"
                val aqiJson = JSONObject(httpGet(aqiUrl))
                aqiJson.optJSONObject("current")?.optInt("us_aqi", 52) ?: 52
            }.getOrDefault(52)

            val root = JSONObject(forecastStr)
            root.put("_aqi", aqiValue)
            root.put("_updatedAt", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))

            prefs.cachedWeatherJson = root.toString()
            parseWeatherJson(root.toString(), city, lat, lon)
        } catch (_: Exception) {
            getCachedOrDefault(context)
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
        }
        return conn.useInputStreamText()
    }

    private fun HttpURLConnection.useInputStreamText(): String {
        return try {
            BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
        } finally {
            disconnect()
        }
    }

    private fun parseWeatherJson(raw: String, cityName: String, lat: Double, lon: Double): WeatherData {
        val root = JSONObject(raw)
        val current = root.getJSONObject("current")
        val dailyObj = root.getJSONObject("daily")
        val hourlyObj = root.getJSONObject("hourly")

        val currentTemp = Math.round(current.optDouble("temperature_2m", 22.0)).toInt()
        val feelsLike = Math.round(current.optDouble("apparent_temperature", currentTemp.toDouble())).toInt()
        val humidity = current.optInt("relative_humidity_2m", 75)
        val weatherCode = current.optInt("weather_code", 3)
        val windSpeed = current.optDouble("wind_speed_10m", 4.8)
        val windDir = windDirectionVietnamese(current.optDouble("wind_direction_10m", 0.0))

        val dailyTimes = dailyObj.getJSONArray("time")
        val dailyMax = dailyObj.getJSONArray("temperature_2m_max")
        val dailyMin = dailyObj.getJSONArray("temperature_2m_min")
        val dailyCodes = dailyObj.getJSONArray("weather_code")
        val dailyRain = dailyObj.optJSONArray("precipitation_probability_max") ?: JSONArray()
        val sunrises = dailyObj.optJSONArray("sunrise") ?: JSONArray()
        val sunsets = dailyObj.optJSONArray("sunset") ?: JSONArray()

        val dailyList = mutableListOf<DailyForecast>()
        for (i in 0 until minOf(dailyTimes.length(), 7)) {
            val d = LocalDate.parse(dailyTimes.getString(i))
            val label = if (i == 0) "Hôm nay" else when (d.dayOfWeek.value) {
                1 -> "Thứ Hai"
                2 -> "Thứ Ba"
                3 -> "Thứ Tư"
                4 -> "Thứ Năm"
                5 -> "Thứ Sáu"
                6 -> "Thứ Bảy"
                else -> "Chủ Nhật"
            }
            dailyList.add(
                DailyForecast(
                    date = d,
                    dayLabel = label,
                    dateShort = "${d.dayOfMonth}/${d.monthValue}",
                    minTemp = Math.round(dailyMin.optDouble(i, 22.0)).toInt(),
                    maxTemp = Math.round(dailyMax.optDouble(i, 32.0)).toInt(),
                    weatherCode = dailyCodes.optInt(i, 3),
                    rainProbability = dailyRain.optInt(i, 0)
                )
            )
        }

        val hourlyTimes = hourlyObj.getJSONArray("time")
        val hourlyTemps = hourlyObj.getJSONArray("temperature_2m")
        val hourlyCodes = hourlyObj.getJSONArray("weather_code")
        val hourlyRain = hourlyObj.optJSONArray("precipitation_probability") ?: JSONArray()

        val nowHour = LocalTime.now().hour
        val startIndex = nowHour.coerceIn(0, maxOf(0, hourlyTimes.length() - 24))
        val hourlyList = mutableListOf<HourlyForecast>()
        for (offset in 0 until minOf(24, hourlyTimes.length() - startIndex)) {
            val idx = startIndex + offset
            val timeStr = hourlyTimes.optString(idx, "00:00")
            val hourPart = timeStr.substringAfter("T", "00:00").take(5)
            hourlyList.add(
                HourlyForecast(
                    label = if (offset == 0) "Bây giờ" else hourPart,
                    temperature = Math.round(hourlyTemps.optDouble(idx, currentTemp.toDouble())).toInt(),
                    weatherCode = hourlyCodes.optInt(idx, weatherCode),
                    rainProbability = hourlyRain.optInt(idx, 0)
                )
            )
        }

        val sunriseStr = sunrises.optString(0, "T06:09").substringAfter("T", "06:09").take(5)
        val sunsetStr = sunsets.optString(0, "T17:39").substringAfter("T", "17:39").take(5)
        val todayMin = dailyList.firstOrNull()?.minTemp ?: currentTemp
        val todayMax = dailyList.firstOrNull()?.maxTemp ?: currentTemp + 6
        val todayRain = dailyList.firstOrNull()?.rainProbability ?: 0

        return WeatherData(
            cityName = cityName,
            latitude = lat,
            longitude = lon,
            currentTemp = currentTemp,
            feelsLike = feelsLike,
            minTemp = todayMin,
            maxTemp = todayMax,
            humidity = humidity,
            windSpeedKmh = windSpeed,
            windDirectionLabel = windDir,
            rainProbability = todayRain,
            weatherCode = weatherCode,
            conditionText = wmoDescription(weatherCode),
            aqi = root.optInt("_aqi", 52),
            sunrise = sunriseStr,
            sunset = sunsetStr,
            updatedAt = root.optString("_updatedAt", LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))),
            hourly = hourlyList,
            daily = dailyList
        )
    }

    fun defaultWeather(cityName: String = "TP. Hồ Chí Minh", lat: Double = 10.8231, lon: Double = 106.6297): WeatherData {
        val today = LocalDate.now()
        val sampleHourly = listOf(
            HourlyForecast("Bây giờ", 22, 3, 0),
            HourlyForecast("07:00", 22, 3, 0),
            HourlyForecast("08:00", 23, 2, 0),
            HourlyForecast("09:00", 25, 2, 0),
            HourlyForecast("10:00", 27, 2, 0),
            HourlyForecast("11:00", 29, 2, 0),
            HourlyForecast("12:00", 30, 3, 0),
            HourlyForecast("13:00", 31, 3, 0),
            HourlyForecast("14:00", 31, 3, 0),
            HourlyForecast("15:00", 31, 3, 0),
            HourlyForecast("16:00", 30, 3, 0),
            HourlyForecast("17:00", 28, 3, 0),
            HourlyForecast("18:00", 27, 3, 0),
            HourlyForecast("19:00", 26, 3, 0),
            HourlyForecast("20:00", 25, 3, 0),
            HourlyForecast("21:00", 25, 3, 0),
            HourlyForecast("22:00", 24, 3, 0),
            HourlyForecast("23:00", 24, 3, 0)
        )
        val dayTemps = listOf(
            Triple(22, 32, 0),
            Triple(23, 33, 4),
            Triple(24, 33, 10),
            Triple(26, 34, 12),
            Triple(25, 34, 18),
            Triple(26, 34, 45),
            Triple(26, 34, 29)
        )
        val sampleDaily = dayTemps.mapIndexed { idx, (minT, maxT, rain) ->
            val d = today.plusDays(idx.toLong())
            val label = if (idx == 0) "Hôm nay" else when (d.dayOfWeek.value) {
                1 -> "Thứ Hai"; 2 -> "Thứ Ba"; 3 -> "Thứ Tư"
                4 -> "Thứ Năm"; 5 -> "Thứ Sáu"; 6 -> "Thứ Bảy"; else -> "Chủ Nhật"
            }
            DailyForecast(d, label, "${d.dayOfMonth}/${d.monthValue}", minT, maxT, if (rain > 20) 80 else 3, rain)
        }
        return WeatherData(
            cityName = cityName,
            latitude = lat,
            longitude = lon,
            currentTemp = 22,
            feelsLike = 23,
            minTemp = 22,
            maxTemp = 32,
            humidity = 75,
            windSpeedKmh = 4.8,
            windDirectionLabel = "Hướng Bắc",
            rainProbability = 0,
            weatherCode = 3,
            conditionText = "Nhiều mây",
            aqi = 74,
            sunrise = "06:09",
            sunset = "17:39",
            updatedAt = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
            hourly = sampleHourly,
            daily = sampleDaily
        )
    }
}
