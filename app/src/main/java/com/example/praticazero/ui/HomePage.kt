package com.example.praticazero.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.praticazero.MainViewModel
import com.example.praticazero.R
import com.example.praticazero.ui.model.Forecast
import com.example.praticazero.ui.model.Weather
import java.text.DecimalFormat

@Composable
fun HomePage(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    Column {
        val name = viewModel.city

        if (name == null) {
            Text(
                text = "Selecione uma cidade!",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        } else {
            val cities = viewModel.cities.collectAsStateWithLifecycle(emptyMap()).value
            val city = cities[name]
            val weather = viewModel.weather.collectAsStateWithLifecycle(emptyMap())
                .value[name] ?: Weather.LOADING
            val forecasts = viewModel.forecast.collectAsStateWithLifecycle(emptyMap())
                .value[name]
            LaunchedEffect(name) {
                viewModel.loadWeather(name)
                viewModel.loadForecast(name)
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = weather.imgUrl,
                    modifier = Modifier.size(140.dp),
                    placeholder = painterResource(id = R.drawable.loading),
                    error = painterResource(id = R.drawable.loading),
                    contentDescription = "Imagem"
                )
                Spacer(modifier = Modifier.size(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = name, fontSize = 28.sp)

                        if (city != null) {
                            val icon = if (city.monitored) Icons.Filled.Notifications
                            else Icons.Outlined.Notifications

                            Spacer(modifier = Modifier.size(8.dp))
                            Icon(
                                imageVector = icon,
                                contentDescription = "Monitorada?",
                                modifier = Modifier.size(32.dp).clickable {
                                    viewModel.update(city.copy(monitored = !city.monitored))
                                }
                            )
                        }
                    }
                    Text(text = weather.desc, fontSize = 22.sp)
                    Text(text = "Temp: ${weather.temp}℃", fontSize = 22.sp)
                }
            }

            if (forecasts.isNullOrEmpty()) {
                Text("Carregando previsão...", fontSize = 18.sp)
            } else {
                LazyColumn {
                    items(items = forecasts) { forecast ->
                        ForecastItem(forecast, onClick = { })
                    }
                }
            }
        }
    }
}

@Composable
fun ForecastItem(
    forecast: Forecast,
    modifier: Modifier = Modifier,
    onClick: (Forecast) -> Unit
) {
    val format = DecimalFormat("#.0")
    val tempMin = format.format(forecast.tempMin)
    val tempMax = format.format(forecast.tempMax)
    Row(
        modifier = modifier.fillMaxWidth().padding(12.dp)
            .clickable(onClick = { onClick(forecast) }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = forecast.imgUrl,
            modifier = Modifier.size(70.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem"
        )
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Localized description",
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.size(16.dp))
        Column {
            Text(text = forecast.weather, fontSize = 24.sp)
            Row {
                Text(text = forecast.date, fontSize = 20.sp)
                Spacer(modifier = Modifier.size(12.dp))
                Text(text = "Min: $tempMin℃", fontSize = 16.sp)
                Spacer(modifier = Modifier.size(12.dp))
                Text(text = "Max: $tempMax℃", fontSize = 16.sp)
            }
        }
    }
}