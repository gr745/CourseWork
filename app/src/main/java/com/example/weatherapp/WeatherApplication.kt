package com.example.weatherapp

import android.app.Application
import com.example.weatherapp.data.AppContainer
import com.example.weatherapp.data.DefaultAppContainer



class WeatherApplication : Application() {
    lateinit var container: AppContainer

    companion object {
        lateinit var instance: WeatherApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = DefaultAppContainer()
    }
}