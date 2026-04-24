package com.example.weatherapp.data.model

import com.google.gson.annotations.SerializedName
data class DailyUnits(
    @SerializedName("temperature_2m_max")
    val temperatureMax: String,
    @SerializedName("temperature_2m_min")
    val temperatureMin: String
)