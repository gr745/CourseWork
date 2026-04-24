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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.WeatherApplication
import com.example.weatherapp.data.model.CityWeather
import com.example.weatherapp.ui.citylist.WeatherViewModel
import com.example.weatherapp.ui.citylist.WeatherViewModelFactory
import com.example.weatherapp.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    viewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModelFactory(
            WeatherApplication.instance.container.weatherRepository
        )
    ),
    onCityClick: (CityWeather) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var newCityName by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.weather_forecast)) },
                actions = {
                    IconButton(onClick = { viewModel.toggleAddCityMode() }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_city))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {

            if (uiState.isAddingCity) {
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
                            value = newCityName,
                            onValueChange = { newCityName = it },
                            label = { Text(stringResource(R.string.city_name_label)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (newCityName.isNotBlank()) {
                                viewModel.addCity(newCityName)
                                newCityName = ""
                            }
                        }) {
                            Text(stringResource(R.string.add_button))
                        }
                        IconButton(onClick = { viewModel.toggleAddCityMode() }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close_button))
                        }
                    }
                }
            }


            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }


            uiState.errorMessage?.let { message ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        color = Color(0xFFC62828)
                    )
                }
            }

            if (uiState.cities.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌤️", fontSize = 64.sp)
                        Text(
                            stringResource(R.string.no_cities),
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        Text(
                            stringResource(R.string.tap_plus_to_add),
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                }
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
                            text = "${stringResource(R.string.max_temp)}: ${todayForecast.maxTemp}${stringResource(R.string.temperature_unit)}",
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${stringResource(R.string.min_temp)}: ${todayForecast.minTemp}${stringResource(R.string.temperature_unit)}",
                            color = Color.Gray
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.delete_city),
                        tint = Color.Red.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}