package com.example.praticazero.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.praticazero.MainViewModel
import com.example.praticazero.R
import com.example.praticazero.ui.model.Forecast
import java.text.DecimalFormat

@Composable
fun HomePage(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel
) {
    Column {
        val name = viewModel.city

        if (name == null) {
            Text(
                text = "Selecione uma cidade!",
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )

        } else {
            val weather = viewModel.weather(name)
            val city = viewModel.cities.find { it.name == name }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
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
                    val city = viewModel.cities.find { it.name == name }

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
                                    viewModel.update(city = city.copy(monitored = !city.monitored))
                                }
                            )
                        }
                    }
                    Text(text = weather.desc, fontSize = 22.sp)
                    Text(text = "Temp: ${weather.temp}℃", fontSize = 22.sp)
                }
            }

            val forecasts = viewModel.forecast(name)
            if (forecasts.isNullOrEmpty()) {
                Text("Carregando previsão...", fontSize = 18.sp)
            } else {
                forecasts.forEach { forecast ->
                    ForecastItem(forecast, onClick = { })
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
    )
    {
        AsyncImage( // Substitui o Icon
            model = forecast.imgUrl,
            modifier = modifier.size(70.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem"
        )
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Localized description",
            modifier = modifier.size(48.dp)
        )
        Spacer(modifier = modifier.size(16.dp))
        Column {
            Text(modifier = modifier, text = forecast.weather, fontSize = 24.sp)
            Row {
                Text(modifier = modifier, text = forecast.date, fontSize = 20.sp)
                Spacer(modifier = modifier.size(12.dp))
                Text(modifier = modifier, text = "Min: $tempMin℃", fontSize = 16.sp)
                Spacer(modifier = modifier.size(12.dp))
                Text(modifier = modifier, text = "Max: $tempMax℃", fontSize = 16.sp)
            }
        }
    }
}

