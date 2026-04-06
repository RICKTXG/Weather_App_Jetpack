package io.snapstop.weatherdbu.data.api


import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude")         lat: Double,
        @Query("longitude")        lon: Double,
        @Query("current")          current: String = "temperature_2m,apparent_temperature,weathercode,windspeed_10m,relativehumidity_2m,uv_index,precipitation_probability",
        @Query("hourly")           hourly: String  = "temperature_2m,weathercode,precipitation_probability",
        @Query("daily")            daily: String   = "weathercode,temperature_2m_max,temperature_2m_min,sunrise,sunset",
        @Query("wind_speed_unit")  windUnit: String = "kmh",
        @Query("timezone")         tz: String = "auto",
        @Query("forecast_days")    days: Int = 7
    ): WeatherResponse
}