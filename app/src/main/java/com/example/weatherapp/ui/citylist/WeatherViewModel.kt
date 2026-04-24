package com.example.weatherapp.ui.citylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun addCity(cityName: String, country: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                // 1. Получаем координаты города
                val cities = repository.getCityCoordinates(cityName, country)
                if (cities.isEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Город не найден"
                    )
                    return@launch
                }
                val city = cities.first()

                // 2. Получаем прогноз погоды по координатам
                val weather = repository.getWeatherForecast(city.latitude, city.longitude)
                val cityWeather = weather.copy(cityName = city.name)

                // 3. Добавляем в список (пока без дубликатов)
                val currentCities = _uiState.value.cities.toMutableList()
                if (currentCities.none { it.cityName.equals(city.name, ignoreCase = true) }) {
                    currentCities.add(cityWeather)
                }
                _uiState.value = _uiState.value.copy(
                    cities = currentCities,
                    isLoading = false,
                    isAddingCity = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Ошибка: ${e.message}"
                )
            }
        }
    }

    fun removeCity(cityName: String) {
        val updatedCities = _uiState.value.cities.filter { it.cityName != cityName }
        _uiState.value = _uiState.value.copy(cities = updatedCities)
    }

    fun toggleAddCityMode() {
        _uiState.value = _uiState.value.copy(isAddingCity = !_uiState.value.isAddingCity)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

