package com.example.praticazero.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.praticazero.MainViewModel
import com.example.praticazero.R
import com.example.praticazero.ui.model.Weather
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

@Composable
fun MapPage(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    val context = LocalContext.current
    val hasLocationPermission = remember {
        ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    val camPosState = rememberCameraPositionState()

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        onMapClick = { viewModel.addCity(it) },
        cameraPositionState = camPosState,
        properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
        uiSettings = MapUiSettings(myLocationButtonEnabled = true)
    ) {
        val cities = viewModel.cities.collectAsStateWithLifecycle(emptyMap()).value
        val weatherMap = viewModel.weather.collectAsStateWithLifecycle(emptyMap()).value

        cities.values.forEach { city ->
            key(city.name) {
                if (city.location != null) {
                    val weather = weatherMap[city.name] ?: Weather.LOADING
                    LaunchedEffect(city.name) {
                        viewModel.loadWeather(city.name)
                    }
                    LaunchedEffect(weather) {
                        viewModel.loadBitmap(city.name)
                    }
                    val image = weather.bitmap
                        ?: ContextCompat.getDrawable(context, R.drawable.loading)!!.toBitmap()
                    val icon = BitmapDescriptorFactory.fromBitmap(image.scale(120, 120))
                    val desc = if (weather == Weather.LOADING) "Carregando clima..."
                    else weather.desc

                    Marker(
                        state = rememberUpdatedMarkerState(position = city.location),
                        icon = icon,
                        title = city.name,
                        snippet = desc
                    )
                }
            }
        }
    }
}