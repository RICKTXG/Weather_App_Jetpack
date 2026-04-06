package io.snapstop.weatherdbu.ui


data class WeatherUiState(
    val isLoading: Boolean = false,
    val cityName: String = "",
    val temperature: Double = 0.0,
    val feelsLike: Double = 0.0,
    val weatherCode: Int = 0,
    val windSpeed: Double = 0.0,
    val humidity: Int = 0,
    val uvIndex: Double = 0.0,
    val precipProb: Int = 0,
    val hourlyTimes: List<String> = emptyList(),
    val hourlyTemps: List<Double> = emptyList(),
    val hourlyCodes: List<Int> = emptyList(),
    val hourlyPrecip: List<Int> = emptyList(),
    val dailyDates: List<String> = emptyList(),
    val dailyCodes: List<Int> = emptyList(),
    val dailyMax: List<Double> = emptyList(),
    val dailyMin: List<Double> = emptyList(),
    val error: String? = null
)