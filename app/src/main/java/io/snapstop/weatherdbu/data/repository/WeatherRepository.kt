package io.snapstop.weatherdbu.data.repository

import io.snapstop.weatherdbu.data.api.WeatherApiService
import io.snapstop.weatherdbu.data.api.WeatherResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApiService
) {
    suspend fun getWeather(lat: Double, lon: Double): Result<WeatherResponse> =
        withContext(Dispatchers.IO) {
            runCatching { api.getWeather(lat, lon) }
        }
}