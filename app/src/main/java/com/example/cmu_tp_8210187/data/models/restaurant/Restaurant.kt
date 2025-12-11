package com.example.cmu_tp_8210187.data.models.restaurant

import androidx.room.Entity
import androidx.room.PrimaryKey

// Modelo principal usado na aplicação
data class Restaurant(
    val id: Int,
    val name: String,
    val address: String,
    var telephone: String,
    val rating: Float,
    val reviews: Int, // List<Review>
    val distanceFromUser: Float,
    val distanceFromUserUnit: String,
    val imageResId: Int,
    val lat: Double,
    val lng: Double
)

data class PlacesResponse(
    val results: List<RestaurantGoogleMaps>
)

data class RestaurantGoogleMaps(
    val name: String,
    val geometry: Geometry,
    val vicinity: String,
)

// Modelo de geometria (localização) retornado pela API do Google Places
data class Geometry(
    val location: Location
)

// Modelo de localização (latitude e longitude)
data class Location(
    val lat: Double,
    val lng: Double
)

// Entidade Room para armazenar restaurantes localmente
@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val address: String,
    val telephone: String,
    val rating: Float,
    val reviewsCount: Int, // Lista de reviews alterar depois
    val distanceFromUser: Float,
    val distanceFromUserUnit: String,
    val imageResId: Int,
    val lat: Double,
    val lng: Double
)

// Função de extensão para converter um modelo `Restaurant` para uma entidade `RestaurantEntity`
fun Restaurant.toEntity(): RestaurantEntity {
    return RestaurantEntity(
        id = this.id,
        name = this.name,
        address = this.address,
        telephone = this.telephone,
        rating = this.rating,
        reviewsCount = this.reviews,
        distanceFromUser = this.distanceFromUser,
        distanceFromUserUnit = this.distanceFromUserUnit,
        imageResId = this.imageResId,
        lat = this.lat,
        lng = this.lng
    )
}

// Função de extensão para converter uma entidade `RestaurantEntity` de volta para o modelo `Restaurant`
fun RestaurantEntity.toModel(): Restaurant {
    return Restaurant(
        id = this.id,
        name = this.name,
        address = this.address,
        telephone = this.telephone,
        rating = this.rating,
        reviews = this.reviewsCount,
        distanceFromUser = this.distanceFromUser,
        distanceFromUserUnit = this.distanceFromUserUnit,
        imageResId = this.imageResId,
        lat = this.lat,
        lng = this.lng
    )
}
