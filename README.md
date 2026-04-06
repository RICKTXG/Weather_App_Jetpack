# ⛅ WeatherDBU

A modern, single-screen Android weather app built with Jetpack Compose featuring a **dynamic UI that changes theme based on live weather conditions**.

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)

---

## ✨ Features

- 🌡️ **Live weather data** — temperature, feels like, humidity, wind speed, UV index, rain probability
- 🎨 **Dynamic theming** — gradient background changes automatically with weather conditions
- 📍 **GPS location** — auto-detects your current location
- 🔍 **City search** — manually search any city worldwide
- 🕐 **24-hour hourly forecast** — scrollable hourly breakdown
- 📅 **7-day daily forecast** — weekly weather at a glance
- 🆓 **No API key required** — powered by Open-Meteo (free & open source)
- 💎 **Glassmorphism UI** — frosted glass cards over animated gradients

---

## 📸 Screenshots

| Sunny | Rainy | Storm |
|-------|-------|-------|
| ☀️ Sky blue gradient | 🌧️ Deep navy gradient | ⛈️ Dark gradient |

> *Add your screenshots here*

---

## 🏗️ Architecture
<img width="455" height="143" alt="arc1" src="https://github.com/user-attachments/assets/175e593a-54ef-4139-9fb9-542bd74c4bbf" />

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Repository Pattern |
| DI | Hilt |
| Networking | Retrofit 2, OkHttp, Gson |
| Location | Google Play Services (FusedLocationProvider) |
| Async | Kotlin Coroutines, StateFlow |
| Annotation Processing | KSP |
| API | Open-Meteo (free, no key needed) |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 26+
- No API key needed

### Installation

1. **Clone the repo**
```bash
   git clone https://github.com/RICKTXG/Weather_App_Jetpack.git
```

2. **Open in Android Studio**


<img width="373" height="38" alt="arc2" src="https://github.com/user-attachments/assets/7aba25f1-01b7-48f2-822a-f4b94f2c1d0e" />


3. **Sync Gradle and run**


<img width="412" height="49" alt="Arc3" src="https://github.com/user-attachments/assets/c7ac26ef-dc81-42ab-8547-e749cee825fa" />

> No `.env` file, no API keys, no setup — just clone and run.

---

## 📦 Dependencies
```toml
AGP         = "8.9.1"
Kotlin      = "2.0.21"
Compose BOM = "2024.09.00"
Hilt        = "2.51.1"
Retrofit    = "2.11.0"
Room        = "2.6.1"
KSP         = "2.0.21-1.0.28"
```

---

## 🌤️ Weather Themes

The UI gradient changes dynamically based on live weather code:

| Condition | Theme |
|-----------|-------|
| ☀️ Clear sky | Bright sky blue |
| 🌤️ Partly cloudy | Soft blue-gray |
| ☁️ Overcast | Muted slate gray |
| 🌧️ Rain | Deep navy blue |
| ❄️ Snow | Icy pale blue |
| ⛈️ Thunderstorm | Near black |
| 🌫️ Fog | Cool gray |

---



















