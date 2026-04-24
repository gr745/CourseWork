package com.example.weatherapp.data

import com.example.weatherapp.data.model.CityResponse
import com.example.weatherapp.data.model.CityWeather
import com.example.weatherapp.data.model.DayForecast
import com.example.weatherapp.data.remote.CityApiService
import com.example.weatherapp.data.remote.WeatherApiService

class NetworkWeatherRepository(
    private val cityApiService: CityApiService,
    private val weatherApiService: WeatherApiService,
    private val apiKey: String
) : WeatherRepository {

    override suspend fun getCityCoordinates(cityName: String, country: String?): List<CityResponse> {
        return cityApiService.getCityCoordinates(apiKey, cityName, country)
    }

    override suspend fun getWeatherForecast(lat: Double, lon: Double, days: Int): CityWeather {
        val response = weatherApiService.getDailyForecast(lat, lon, days = days)
        val daily = response.daily ?: throw Exception("No daily forecast data")
        val daysList = daily.time.mapIndexed { index, date ->
            DayForecast(
                date = date,
                maxTemp = daily.temperatureMax.getOrElse(index) { 0.0 },
                minTemp = daily.temperatureMin.getOrElse(index) { 0.0 },
                weatherCode = daily.weatherCode.getOrElse(index) { 0 },
                sunrise = daily.sunrise?.getOrElse(index) { null },
                sunset = daily.sunset?.getOrElse(index) { null }
            )
        }
        return CityWeather(
            cityName = "",  // будет заполнено во ViewModel после получения названия города
            latitude = lat,
            longitude = lon,
            dailyForecast = daysList
        )
    }
}