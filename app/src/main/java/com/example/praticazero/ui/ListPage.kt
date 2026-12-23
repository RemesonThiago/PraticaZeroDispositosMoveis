package com.example.praticazero.ui

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.praticazero.MainViewModel
import com.example.praticazero.R
import com.example.praticazero.ui.model.City
import com.example.praticazero.ui.model.Weather
import com.example.praticazero.ui.nav.Route

@Composable
fun ListPage(modifier: Modifier = Modifier, viewModel: MainViewModel) {
    val cityMap = viewModel.cities.collectAsStateWithLifecycle(emptyMap()).value
    val cityList = cityMap.values.toList().sortedBy { it.name }
    val weatherMap = viewModel.weather.collectAsStateWithLifecycle(emptyMap()).value
    val activity = LocalActivity.current as Activity

    LazyColumn(modifier = modifier.fillMaxSize().padding(8.dp)) {
        items(items = cityList, key = { it.name }) { city ->
            LaunchedEffect(city.name) {
                viewModel.loadWeather(city.name)
            }
            CityItem(
                city = city,
                weather = weatherMap[city.name] ?: Weather.LOADING,
                onClose = {
                    viewModel.remove(city)
                    Toast.makeText(activity, "Fechar: ${city.name}", Toast.LENGTH_SHORT).show()
                },
                onClick = {
                    viewModel.city = city.name
                    viewModel.page = Route.Home
                    Toast.makeText(activity, "Cidade selecionada: ${city.name}",
                        Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

@Composable
fun CityItem(
    city: City,
    weather: Weather,
    onClick: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val desc = when (weather) {
        Weather.LOADING -> "Carregando clima..."
        Weather.ERROR -> "Erro ao carregar o clima"
        else -> weather.desc
    }

    Row(
        modifier = modifier.fillMaxWidth().padding(8.dp).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = weather.imgUrl,
            modifier = Modifier.size(75.dp),
            error = painterResource(id = R.drawable.loading),
            contentDescription = "Imagem"
        )
        Icon(Icons.Rounded.FavoriteBorder, contentDescription = "Favorito")
        Spacer(modifier = Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = city.name, fontSize = 24.sp)
                Spacer(modifier = Modifier.size(8.dp))
                Icon(
                    imageVector = if (city.monitored) Icons.Filled.Notifications
                    else Icons.Outlined.Notifications,
                    contentDescription = "Monitorada?",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(text = desc, fontSize = 16.sp)
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Remover cidade")
        }
    }
}