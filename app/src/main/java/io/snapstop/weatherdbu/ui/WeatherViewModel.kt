package io.snapstop.weatherdbu.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.snapstop.weatherdbu.data.api.WeatherResponse
import io.snapstop.weatherdbu.data.repository.WeatherRepository
import io.snapstop.weatherdbu.location.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun fetchByLocation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            locationHelper.getCurrentLocation()
                .onSuccess { loc -> fetchWeather(loc.lat, loc.lon, loc.cityName) }
                .onFailure { _uiState.update { s -> s.copy(isLoading = false, error = it.message) } }
        }
    }

    fun searchCity(city: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            locationHelper.geocodeCity(city)
                .onSuccess { loc -> fetchWeather(loc.lat, loc.lon, loc.cityName) }
                .onFailure { _uiState.update { s -> s.copy(isLoading = false, error = "City not found") } }
        }
    }

    private suspend fun fetchWeather(lat: Double, lon: Double, city: String) {
        repository.getWeather(lat, lon)
            .onSuccess { response -> _uiState.update { mapToUiState(response, city) } }
            .onFailure { _uiState.update { s -> s.copy(isLoading = false, error = "Network error") } }
    }

    private fun mapToUiState(r: WeatherResponse, city: String) = WeatherUiState(
        isLoading     = false,
        cityName      = city,
        temperature   = r.current.temperature,
        feelsLike     = r.current.feelsLike,
        weatherCode   = r.current.weatherCode,
        windSpeed     = r.current.windSpeed,
        humidity      = r.current.humidity,
        uvIndex       = r.current.uvIndex,
        precipProb    = r.current.precipProb,
        hourlyTimes   = r.hourly.time.take(24),
        hourlyTemps   = r.hourly.temperature.take(24),
        hourlyCodes   = r.hourly.weatherCode.take(24),
        hourlyPrecip  = r.hourly.precipProb.take(24),
        dailyDates    = r.daily.time,
        dailyCodes    = r.daily.weatherCode,
        dailyMax      = r.daily.tempMax,
        dailyMin      = r.daily.tempMin
    )
}