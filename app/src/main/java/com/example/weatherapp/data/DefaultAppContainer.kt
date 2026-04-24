package com.example.weatherapp.data

import com.example.weatherapp.data.remote.CityApiService
import com.example.weatherapp.data.remote.WeatherApiService
import com.example.weatherapp.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DefaultAppContainer : AppContainer {

    private val BASE_URL_NINJAS = "https://api.api-ninjas.com/"
    private val BASE_URL_WEATHER = "https://api.open-meteo.com/"

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofitNinjas: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_NINJAS)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val retrofitWeather: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_WEATHER)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val cityApiService: CityApiService by lazy {
        retrofitNinjas.create(CityApiService::class.java)
    }

    private val weatherApiService: WeatherApiService by lazy {
        retrofitWeather.create(WeatherApiService::class.java)
    }

    override val weatherRepository: WeatherRepository by lazy {
        NetworkWeatherRepository(
            cityApiService = cityApiService,
            weatherApiService = weatherApiService,
            apiKey = BuildConfig.API_NINJAS_KEY
        )
    }
}