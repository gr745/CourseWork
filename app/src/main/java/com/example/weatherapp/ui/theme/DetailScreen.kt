package com.example.weatherapp.ui.theme

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.R
import com.example.weatherapp.data.model.CityWeather
import com.example.weatherapp.data.model.DayForecast
import com.example.weatherapp.util.WeatherUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    cityWeather: CityWeather,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cityWeather.cityName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back_button))
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF0F4F8))
        ) {
            item {
                CurrentWeatherCard(cityWeather)
            }

            item {
                Text(
                    text = stringResource(R.string.forecast_for_days, cityWeather.dailyForecast.size),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }

            itemsIndexed(cityWeather.dailyForecast) { index, day ->
                DailyWeatherCard(day = day, isToday = index == 0)
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(cityWeather: CityWeather) {
    val today = cityWeather.dailyForecast.firstOrNull() ?: return

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1976D2))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = WeatherUtils.getWeatherEmoji(today.weatherCode),
                fontSize = 72.sp
            )

            Text(
                text = WeatherUtils.getWeatherDescription(today.weatherCode),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.max_temp), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text(
                        "${today.maxTemp}${stringResource(R.string.temperature_unit)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.min_temp), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text(
                        "${today.minTemp}${stringResource(R.string.temperature_unit)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            if (today.sunrise != null || today.sunset != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    today.sunrise?.let {
                        val time = it.split("T").getOrNull(1)?.substring(0, 5) ?: "--:--"
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.sunrise), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Text(time, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    today.sunset?.let {
                        val time = it.split("T").getOrNull(1)?.substring(0, 5) ?: "--:--"
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.sunset), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            Text(time, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DailyWeatherCard(day: DayForecast, isToday: Boolean) {
    val date = try {
        LocalDate.parse(day.date, DateTimeFormatter.ISO_DATE)
            .format(DateTimeFormatter.ofPattern("dd MMMM"))
    } catch (e: Exception) {
        day.date
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isToday) stringResource(R.string.today) else date,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 16.sp
                )
                Text(
                    text = WeatherUtils.getWeatherDescription(day.weatherCode),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Text(
                text = WeatherUtils.getWeatherEmoji(day.weatherCode),
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${day.maxTemp}°",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${day.minTemp}°",
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }
        }
    }
}