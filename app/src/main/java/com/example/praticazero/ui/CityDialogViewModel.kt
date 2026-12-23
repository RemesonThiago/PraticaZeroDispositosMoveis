package com.example.praticazero.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.praticazero.api.WeatherService
import com.example.praticazero.ui.model.City
import com.google.android.gms.maps.model.LatLng
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CityDialogViewModel(private val service: WeatherService) : ViewModel() {
    val query = MutableStateFlow("")
    val loading = MutableStateFlow(false)
    val suggestions = MutableStateFlow<List<City>>(emptyList())

    init {
        viewModelScope.launch {
            query
                .debounce(400.milliseconds)
                .map { it.trim() }
                .distinctUntilChanged()
                .mapLatest { text ->
                    if (text.length < 3) {
                        loading.value = false
                        suggestions.value
                    } else {
                        loading.value = true
                        searchCities(text)
                    }
                }.collect { cities ->
                    loading.value = false
                    suggestions.value = cities
                }
        }
    }

    private suspend fun searchCities(query: String): List<City> {
        try {
            val res = service.search(query)
            val cities = res?.map {
                City(it.name!!, location = LatLng(it.lat!!, it.lon!!))
            }
            return cities ?: emptyList()
        } catch (e: Exception) {
            return emptyList()
        }
    }

    fun changeQuery(value: String) {
        query.update { value }
    }

    fun reset() {
        query.update { "" }
        suggestions.update { emptyList() }
    }
}

class CityDialogViewModelFactory(
    private val weatherService: WeatherService) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CityDialogViewModel::class.java)) {
            return CityDialogViewModel(weatherService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}