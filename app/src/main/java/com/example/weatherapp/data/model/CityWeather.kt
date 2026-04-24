package com.example.weatherapp.data.model;

data class CityWeather(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val dailyForecast: List<DayForecast>
)