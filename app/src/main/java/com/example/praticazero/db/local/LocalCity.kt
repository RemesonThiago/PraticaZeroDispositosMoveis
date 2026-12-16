package com.example.praticazero.db.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.praticazero.ui.model.City
import com.google.android.gms.maps.model.LatLng

@Entity
data class LocalCity (
    @PrimaryKey
    var name: String,
    var latitude : Double,
    var longitude : Double,
    var monitored : Boolean
)
fun LocalCity.toCity() = City(
    name = this.name,
    location = LatLng(this.latitude, this.longitude),
    monitored = this.monitored
)
fun City.toLocalCity() = LocalCity(
    name = this.name,
    latitude = this.location?.latitude?:0.0,
    longitude = this.location?.longitude?:0.0,
    monitored = this.monitored
)
