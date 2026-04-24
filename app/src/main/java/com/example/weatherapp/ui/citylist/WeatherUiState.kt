package com.example.weatherapp.ui.citylist

import com.example.weatherapp.data.model.CityWeather


data class WeatherUiState(
    val cities: List<CityWeather> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAddingCity: Boolean = false
)