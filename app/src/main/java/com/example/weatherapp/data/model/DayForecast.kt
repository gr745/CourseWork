package com.example.weatherapp.data.model

data class DayForecast(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val weatherCode: Int,
    val sunrise: String?,
    val sunset: String?
)