package com.example.apliaciondeclima

// Clima
data class OpenMeteoResponse(
    val current: CurrentWeather
)

data class CurrentWeather(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val wind_speed_10m: Double,
    val weather_code: Int
)

// Geocodificación
data class GeocodingResponse(
    val results: List<GeoResult>?
)

data class GeoResult(
    val name: String,
    val country: String,
    val admin1: String?,   // Estado/Provincia
    val latitude: Double,
    val longitude: Double
)