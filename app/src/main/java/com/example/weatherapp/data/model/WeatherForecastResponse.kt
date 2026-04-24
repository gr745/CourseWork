package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class WeatherForecastResponse(
    val latitude: Double,
    val longitude: Double,
    @SerializedName("daily")
    val daily: DailyWeather?,
    @SerializedName("daily_units")
    val dailyUnits: DailyUnits?
)