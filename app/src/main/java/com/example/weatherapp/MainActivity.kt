package com.example.weatherapp

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.util.CityListScreen

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherapp.data.model.CityWeather
import com.example.weatherapp.ui.theme.DetailScreen
import com.google.gson.Gson
import java.net.URLDecoder
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherAppTheme {
                WeatherNavGraph()
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun WeatherNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "city_list") {
        composable("city_list") {
            CityListScreen(
                onCityClick = { cityWeather ->
                    val json = Gson().toJson(cityWeather)
                    val encoded = URLEncoder.encode(json, "UTF-8")
                    navController.navigate("detail/$encoded")
                }
            )
        }
        composable(
            route = "detail/{cityWeather}",
            arguments = listOf(navArgument("cityWeather") { type = NavType.StringType })
        ) { backStackEntry ->
            val json = backStackEntry.arguments?.getString("cityWeather") ?: ""
            val decoded = URLDecoder.decode(json, "UTF-8")
            val cityWeather = Gson().fromJson(decoded, CityWeather::class.java)
            DetailScreen(
                cityWeather = cityWeather,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}