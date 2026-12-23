
package com.example.praticazero

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.derivedStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.praticazero.api.WeatherService
import com.example.praticazero.db.fb.FBCity
import com.example.praticazero.db.fb.FBDatabase
import com.example.praticazero.db.fb.FBUser
import com.example.praticazero.db.fb.toFBCity
import com.example.praticazero.ui.model.City
import com.example.praticazero.ui.model.User
import com.google.android.gms.maps.model.LatLng
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.praticazero.ui.model.Weather
import com.example.praticazero.api.toWeather
import com.example.praticazero.api.APIWeatherForecast
import com.example.praticazero.api.toForecast
import com.example.praticazero.ui.model.Forecast
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.viewModelScope
import com.example.praticazero.ui.nav.Route
import com.example.praticazero.monitor.ForecastMonitor
import com.example.praticazero.repo.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharingStarted.Companion.Lazily
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(private val repo: Repository, private val service: WeatherService, private val monitor: ForecastMonitor) : ViewModel() {
    private var _city = mutableStateOf<String?>(null)
    var city: String?
        get() = _city.value
        set(tmp) { _city.value = tmp }
    private var _page = mutableStateOf<Route>(Route.Home)
    var page: Route
        get() = _page.value
        set(tmp) { _page.value = tmp }

    private val _cities: Flow<Map<String, City>> = repo.cities.map { cityList ->
        cityList.associateBy { it.name }
    }
    val cities = _cities.stateIn(viewModelScope, Lazily, emptyMap())
    private val _weather = MutableStateFlow<Map<String, Weather>>(emptyMap())
    val weather = _weather.asSharedFlow()
    private val _forecast = MutableStateFlow<Map<String, List<Forecast>?>>(emptyMap())
    val forecast = _forecast.asSharedFlow()
    val user = repo.user.stateIn(viewModelScope, Lazily, null)

    fun remove(city: City) {
        repo.remove(city)
        monitor.cancelCity(city)
    }

    fun add(name: String, location: LatLng? = null) {
        repo.add(
            City(
                name = name, location = location)
        )
    }
    fun update(city: City) {
        repo.update(city)
        monitor.updateCity(city)
    }
    fun addCity(city: City) = repo.add(city)

    fun addCity(name: String) = viewModelScope.launch(Dispatchers.IO) {
        runCatching { service.getLocation(name) }.onSuccess { location ->
            if (location != null) repo.add(City(name = name, location = location))
        }
    }

    fun addCity(location: LatLng) = viewModelScope.launch(Dispatchers.IO) {
        runCatching { service.getName(location.latitude, location.longitude) }.onSuccess { name ->
            if (name != null) repo.add(City(name = name, location = location))
        }
    }

    fun loadForecast(name: String) {
        if (_forecast.value[name] != null) return
        viewModelScope.launch(Dispatchers.Main) {
            runCatching {
                service.getForecast(name)?.toForecast()
            }.onSuccess { forecast ->
                _forecast.update { curr -> curr + (name to forecast) }
            }
        }
    }

    fun loadWeather(name: String) {
        if (_weather.value[name] != null) return
        viewModelScope.launch(Dispatchers.Main) {
            // Status temporário: carregando
            _weather.update { current -> current + (name to Weather.LOADING) }
            runCatching {
                service.getWeather(name)?.toWeather()
            }.onSuccess { weather ->
                _weather.update { curr -> curr + (name to (weather ?: Weather.ERROR)) }
            }.onFailure {
                _weather.update { curr -> curr + (name to Weather.ERROR) }
            }
        }
    }
    fun loadBitmap(name: String) {
        val weather = _weather.value[name]
        if (weather == null || weather == Weather.LOADING || weather == Weather.ERROR ||
            weather.bitmap != null
        ) return
        viewModelScope.launch(Dispatchers.Main) {
            runCatching {
                service.getBitmap(weather.imgUrl)
            }.onSuccess { bitmap ->
                _weather.update { curr -> curr + (name to weather.copy(bitmap = bitmap)) }
            }
        }
    }

    class MainViewModelFactory(
        private val repo: Repository,
        private val service: WeatherService,
        private val monitor: ForecastMonitor
    ) : ViewModelProvider.Factory {

        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repo, service, monitor) as T
            }

            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
