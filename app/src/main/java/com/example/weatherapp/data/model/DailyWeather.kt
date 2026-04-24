package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class DailyWeather(
    val time: List<String>,
    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerializedName("weather_code")
    val weatherCode: List<Int>,
    val sunrise: List<String>?,
    val sunset: List<String>?
)