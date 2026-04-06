package io.snapstop.weatherdbu.data.api


import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: CurrentWeather,
    val hourly: HourlyWeather,
    val daily: DailyWeather
)

data class CurrentWeather(
    @SerializedName("temperature_2m")             val temperature: Double,
    @SerializedName("apparent_temperature")       val feelsLike: Double,
    @SerializedName("weathercode")                val weatherCode: Int,
    @SerializedName("windspeed_10m")              val windSpeed: Double,
    @SerializedName("relativehumidity_2m")        val humidity: Int,
    @SerializedName("uv_index")                   val uvIndex: Double,
    @SerializedName("precipitation_probability")  val precipProb: Int
)

data class HourlyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m")            val temperature: List<Double>,
    @SerializedName("weathercode")               val weatherCode: List<Int>,
    @SerializedName("precipitation_probability") val precipProb: List<Int>
)

data class DailyWeather(
    val time: List<String>,
    @SerializedName("weathercode")           val weatherCode: List<Int>,
    @SerializedName("temperature_2m_max")    val tempMax: List<Double>,
    @SerializedName("temperature_2m_min")    val tempMin: List<Double>,
    val sunrise: List<String>,
    val sunset: List<String>
)