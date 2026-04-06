package io.snapstop.weatherdbu.ui


import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// ── Weather code helpers ──────────────────────────────────────────────────────

fun weatherEmoji(code: Int) = when (code) {
    0                  -> "☀️"
    1, 2               -> "🌤️"
    3                  -> "☁️"
    45, 48             -> "🌫️"
    51, 53, 55         -> "🌦️"
    61, 63, 65         -> "🌧️"
    71, 73, 75, 77     -> "🌨️"
    80, 81, 82         -> "🌦️"
    85, 86             -> "❄️"
    95                 -> "⛈️"
    96, 99             -> "🌩️"
    else               -> "🌡️"
}

fun weatherDescription(code: Int) = when (code) {
    0            -> "Clear Sky"
    1, 2         -> "Partly Cloudy"
    3            -> "Overcast"
    45, 48       -> "Foggy"
    51, 53, 55   -> "Drizzle"
    61, 63, 65   -> "Rainy"
    71, 73, 75   -> "Snowfall"
    80, 81, 82   -> "Rain Showers"
    95           -> "Thunderstorm"
    else         -> "Unknown"
}

// Dynamic gradient based on weather code + time feel
fun dynamicGradient(code: Int): List<Color> = when (code) {
    0            -> listOf(Color(0xFF1A6FC4), Color(0xFF70C8FF))       // sunny blue
    1, 2         -> listOf(Color(0xFF3D7AB5), Color(0xFF91BDD4))       // partly cloudy
    3            -> listOf(Color(0xFF4A5568), Color(0xFF8899AA))       // overcast gray
    45, 48       -> listOf(Color(0xFF6B7280), Color(0xFFB0B7C0))       // fog
    51, 53, 55,
    61, 63, 65,
    80, 81, 82   -> listOf(Color(0xFF2B4C8A), Color(0xFF5A7EC0))       // rain blue-dark
    71, 73, 75,
    77, 85, 86   -> listOf(Color(0xFF4A6FA5), Color(0xFFB3CCE8))       // snow pale
    95, 96, 99   -> listOf(Color(0xFF1A1A2E), Color(0xFF4A4A6A))       // storm dark
    else         -> listOf(Color(0xFF1A6FC4), Color(0xFF70C8FF))
}

// ── Screen ─────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = hiltViewModel(),
    onRequestLocationPermission: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    val gradientColors = dynamicGradient(state.weatherCode)
    val bgColor by animateColorAsState(
        targetValue = gradientColors.first(),
        animationSpec = tween(800), label = "bg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // ── Top bar ──────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search city…", color = Color.White.copy(.6f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(.8f),
                            unfocusedBorderColor = Color.White.copy(.4f),
                            cursorColor = Color.White
                        ),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (searchQuery.isNotBlank()) viewModel.searchCity(searchQuery)
                                showSearch = false
                                searchQuery = ""
                            }) {
                                Icon(Icons.Default.Search, null, tint = Color.White)
                            }
                        }
                    )
                } else {
                    Text(
                        text = if (state.cityName.isNotEmpty()) state.cityName else "Weather",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Default.Search, "Search", tint = Color.White)
                    }
                    IconButton(onClick = {
                        onRequestLocationPermission()
                        viewModel.fetchByLocation()
                    }) {
                        Icon(Icons.Default.LocationOn, "GPS", tint = Color.White)
                    }
                }
            }

            // ── Loading / Error ──────────────────────────────────────────
            if (state.isLoading) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
                return@Column
            }
            state.error?.let {
                GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("⚠️  $it", color = Color.White, modifier = Modifier.padding(16.dp))
                }
                return@Column
            }

            Spacer(Modifier.height(16.dp))

            // ── Hero temperature ─────────────────────────────────────────
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(weatherEmoji(state.weatherCode), fontSize = 72.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${state.temperature.toInt()}°",
                    color = Color.White,
                    fontSize = 88.sp,
                    fontWeight = FontWeight.Thin,
                    letterSpacing = (-4).sp
                )
                Text(
                    weatherDescription(state.weatherCode),
                    color = Color.White.copy(.85f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "Feels like ${state.feelsLike.toInt()}°",
                    color = Color.White.copy(.65f),
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Stats row ────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("💧", "${state.humidity}%", "Humidity")
                    VerticalDivider()
                    StatItem("💨", "${state.windSpeed.toInt()} km/h", "Wind")
                    VerticalDivider()
                    StatItem("☂️", "${state.precipProb}%", "Rain")
                    VerticalDivider()
                    StatItem("🔆", "${state.uvIndex.toInt()}", "UV")
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Hourly forecast ──────────────────────────────────────────
            Text("Hourly", color = Color.White.copy(.7f), fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.hourlyTimes.indices.toList()) { i ->
                        HourlyItem(
                            time  = state.hourlyTimes.getOrNull(i)?.takeLast(5) ?: "",
                            emoji = weatherEmoji(state.hourlyCodes.getOrNull(i) ?: 0),
                            temp  = "${state.hourlyTemps.getOrNull(i)?.toInt() ?: 0}°"
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── 7-day forecast ───────────────────────────────────────────
            Text("7-Day Forecast", color = Color.White.copy(.7f), fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    state.dailyDates.forEachIndexed { i, date ->
                        DailyItem(
                            date  = date.takeLast(5),
                            emoji = weatherEmoji(state.dailyCodes.getOrNull(i) ?: 0),
                            max   = "${state.dailyMax.getOrNull(i)?.toInt() ?: 0}°",
                            min   = "${state.dailyMin.getOrNull(i)?.toInt() ?: 0}°"
                        )
                        if (i < state.dailyDates.lastIndex)
                            HorizontalDivider(color = Color.White.copy(.12f))
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .border(1.dp, Color.White.copy(.25f), RoundedCornerShape(20.dp))
    ) { content() }
}

@Composable
fun StatItem(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 22.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(label, color = Color.White.copy(.65f), fontSize = 11.sp)
    }
}

@Composable
fun VerticalDivider() {
    Box(modifier = Modifier
        .height(48.dp)
        .width(1.dp)
        .background(Color.White.copy(.2f)))
}

@Composable
fun HourlyItem(time: String, emoji: String, temp: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(time, color = Color.White.copy(.7f), fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(4.dp))
        Text(temp, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun DailyItem(date: String, emoji: String, max: String, min: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(date, color = Color.White.copy(.8f), fontSize = 14.sp,
            modifier = Modifier.weight(1f))
        Text(emoji, fontSize = 20.sp, modifier = Modifier.padding(horizontal = 8.dp))
        Text(max, color = Color.White, fontWeight = FontWeight.Bold,
            fontSize = 14.sp, modifier = Modifier.width(36.dp))
        Text(min, color = Color.White.copy(.55f),
            fontSize = 14.sp, modifier = Modifier.width(36.dp))
    }
}