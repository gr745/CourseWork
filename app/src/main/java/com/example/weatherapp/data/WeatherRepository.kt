package com.example.weatherapp.data

import com.example.weatherapp.data.model.CityResponse
import com.example.weatherapp.data.model.CityWeather

interface WeatherRepository {
    suspend fun getCityCoordinates(cityName: String, country: String? = null): List<CityResponse>
    suspend fun getWeatherForecast(lat: Double, lon: Double, days: Int = 7): CityWeather
}