package com.example.praticazero.api

import android.content.Context
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WeatherService (private val context : Context) {
    private var weatherAPI: WeatherServiceAPI
    private val imageLoader = ImageLoader.Builder(context)
        .allowHardware(false).build()

    init {
        val retrofitAPI = Retrofit.Builder()
            .baseUrl(WeatherServiceAPI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()).build()
        weatherAPI = retrofitAPI.create(WeatherServiceAPI::class.java)
    }

    suspend fun getName(lat: Double, lng: Double): String? = withContext(Dispatchers.IO) {
        search("$lat,$lng")?.firstOrNull()?.name
    }

    suspend fun getLocation(name: String): LatLng? = withContext(Dispatchers.IO) {
        val list = search(name)
        // Prefere Pernambuco; se não houver, usa o primeiro resultado
        val location = list?.firstOrNull {
            it.country.equals("Brazil", ignoreCase = true) &&
                    it.region.equals("Pernambuco", ignoreCase = true)
        } ?: list?.firstOrNull()
        val lat = location?.lat
        val lon = location?.lon
        if (lat != null && lon != null) LatLng(lat, lon) else null
    }

    suspend fun search(query: String): List<APILocation>? = withContext(Dispatchers.IO) {
        val call: Call<List<APILocation>?> = weatherAPI.search(query)
        call.execute().body()
    }

    suspend fun getWeather(name: String): APICurrentWeather? = withContext(Dispatchers.IO) {
        val call: Call<APICurrentWeather?> = weatherAPI.weather(name)
        call.execute().body()
    }

    suspend fun getForecast(name: String): APIWeatherForecast? = withContext(Dispatchers.IO) {
        val call: Call<APIWeatherForecast?> = weatherAPI.forecast(name)
        call.execute().body()
    }

    suspend fun getBitmap(imgUrl: String): Bitmap? = withContext(Dispatchers.IO) {
        val request = ImageRequest.Builder(context).data(imgUrl)
            .allowHardware(false).build()
        val response = imageLoader.execute(request)
        response.drawable?.toBitmap()
    }
}