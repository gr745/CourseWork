package com.example.weatherapp.util

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.WeatherApplication
import com.example.weatherapp.data.model.CityWeather
import com.example.weatherapp.ui.citylist.WeatherViewModel
import com.example.weatherapp.ui.citylist.WeatherViewModelFactory
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(
            (WeatherApplication.instance).container.weatherRepository
        )
    ),
    onCityClick: (CityWeather) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var newCityName by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Прогноз погоды") },
                actions = {
                    IconButton(onClick = { viewModel.toggleAddCityMode() }) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить город")
                    }
                }
            )
        },
        snackbarHost = {
            uiState.errorMessage?.let { message ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(message)
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            // Панель добавления города
            if (uiState.isAddingCity) {
                AddCityPanel(
                    cityName = newCityName,
                    onCityNameChange = { newCityName = it },
                    onAddClick = {
                        if (newCityName.isNotBlank()) {
                            viewModel.addCity(newCityName)
                            newCityName = ""
                        }
                    },
                    onDismiss = { viewModel.toggleAddCityMode() }
                )
            }

            // Индикатор загрузки
            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Список городов
            if (uiState.cities.isEmpty() && !uiState.isLoading) {
                EmptyState()
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.cities, key = { it.cityName }) { cityWeather ->
                        CityWeatherCard(
                            cityWeather = cityWeather,
                            onClick = { onCityClick(cityWeather) },
                            onDelete = { viewModel.removeCity(cityWeather.cityName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddCityPanel(
    cityName: String,
    onCityNameChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = cityName,
                onValueChange = onCityNameChange,
                label = { Text("Название города") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = onAddClick) {
                Text("Добавить")
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Закрыть")
            }
        }
    }
}

@Composable
fun CityWeatherCard(
    cityWeather: CityWeather,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val todayForecast = cityWeather.dailyForecast.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = cityWeather.cityName,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                if (todayForecast != null) {
                    Text(
                        text = WeatherUtils.getWeatherDescription(todayForecast.weatherCode),
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (todayForecast != null) {
                    Text(
                        text = WeatherUtils.getWeatherEmoji(todayForecast.weatherCode),
                        fontSize = 36.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "↑ ${todayForecast.maxTemp}°C",
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "↓ ${todayForecast.minTemp}°C",
                            color = Color.Gray
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить город",
                        tint = Color.Red.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🏙️",
                fontSize = 64.sp
            )
            Text(
                text = "Нет добавленных городов",
                fontSize = 18.sp,
                color = Color.Gray
            )
            Text(
                text = "Нажмите + чтобы добавить город",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}