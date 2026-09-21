package com.agroflow.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agroflow.feature.dashboard.data.CurrentWeather
import com.agroflow.feature.dashboard.data.WeatherApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DashboardViewModel : ViewModel() {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(WeatherApiService::class.java)

    private val _weather = MutableStateFlow<CurrentWeather?>(null)
    val weather: StateFlow<CurrentWeather?> = _weather

    fun loadWeather(lat: Double = 4.6097, lon: Double = -74.0817) {
        viewModelScope.launch {
            try {
                val response = apiService.getCurrentWeather(lat, lon)
                _weather.value = response.current_weather
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}