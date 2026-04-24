package com.example.weatherapp.util


import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.weatherapp.R

object WeatherUtils {

    @Composable
    fun getWeatherDescription(code: Int): String {
        val context = LocalContext.current
        return when (code) {
            0 -> context.getString(R.string.weather_clear)
            1, 2, 3 -> context.getString(R.string.weather_partly_cloudy)
            45, 48 -> context.getString(R.string.weather_fog)
            51, 53, 55 -> context.getString(R.string.weather_drizzle)
            56, 57 -> context.getString(R.string.weather_freezing_rain)
            61, 63, 65 -> context.getString(R.string.weather_rain)
            66, 67 -> context.getString(R.string.weather_freezing_rain)
            71, 73, 75 -> context.getString(R.string.weather_snow)
            77 -> context.getString(R.string.weather_snow_grains)
            80, 81, 82 -> context.getString(R.string.weather_showers)
            85, 86 -> context.getString(R.string.weather_snowfall)
            95 -> context.getString(R.string.weather_thunderstorm)
            96, 99 -> context.getString(R.string.weather_thunderstorm_hail)
            else -> context.getString(R.string.weather_unknown)
        }
    }

    fun getWeatherEmoji(code: Int): String = when (code) {
        0 -> "☀️"
        1, 2, 3 -> "⛅"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌧️"
        61, 63, 65, 66, 67 -> "🌧️"
        71, 73, 75, 77 -> "❄️"
        80, 81, 82 -> "🌧️"
        85, 86 -> "🌨️"
        95, 96, 99 -> "⛈️"
        else -> "❓"
    }
}