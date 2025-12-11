package com.example.cmu_tp_8210187.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cmu_tp_8210187.R
import com.example.cmu_tp_8210187.data.models.restaurant.Restaurant
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantGoogleMaps
import com.example.cmu_tp_8210187.data.remote.RetrofitClient
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.utils.LocationService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.launch
import retrofit2.awaitResponse

class RestaurantsViewModel(
    private val restaurantRepository: RestaurantRepository
) : ViewModel() {
    private val api = RetrofitClient.googlePlacesApi

    private val _restaurants = MutableStateFlow<List<Restaurant>>(emptyList())
    val restaurants: StateFlow<List<Restaurant>> = _restaurants

    private val _restaurant = MutableStateFlow<Restaurant?>(null)
    val restaurant: StateFlow<Restaurant?> = _restaurant

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val locationService = LocationService()

    fun fetchNearbyRestaurants(
        latitude: Double,
        longitude: Double,
        radius: Int = 500,
        apiKey: String
    ) {
        viewModelScope.launch {
            try {
                val response = api.getNearbyRestaurants(
                    location = "$latitude,$longitude",
                    radius = radius,
                    apiKey = apiKey
                ).awaitResponse()

                if (response.isSuccessful) {
                    val places = response.body()?.results

                    if (places != null) {
                        val mappedRestaurants = places.map { place ->
                            mapToRestaurant(place, latitude, longitude)
                        }

                        for (item in mappedRestaurants) {
                            restaurantRepository.addRestaurant(item)
                        }
                        restaurantRepository.syncRestaurantsToFirestore()

                        _restaurants.value = mappedRestaurants
                    } else {
                        _restaurants.value = emptyList()
                    }
                } else {
                    _restaurants.value = emptyList()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _restaurants.value = emptyList()
            }
        }
    }

    private fun mapToRestaurant(
        place: RestaurantGoogleMaps,
        userLat: Double,
        userLng: Double
    ): Restaurant {
        return Restaurant(
            id = place.name.hashCode(), // hashmap do nome, unico supostamente, pode servir como id
            name = place.name,
            address = place.vicinity,
            telephone = "",
            rating = 0f,
            reviews = 0,
            distanceFromUser = locationService.calculateDistance(userLat, userLng, place.geometry.location.lat, place.geometry.location.lng),
            distanceFromUserUnit = "m",
            imageResId = R.drawable.rest,
            lat = place.geometry.location.lat,
            lng = place.geometry.location.lng
        )
    }

    fun fetchRestaurantById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _restaurant.value = restaurantRepository.getRestaurantById(id.toInt())
            } catch (e: Exception) {

            } finally {
                _isLoading.value = false
            }
        }
    }

    fun syncDataFromFirestore() {
        viewModelScope.launch {
            restaurantRepository.syncRestaurantsFromFirestore()
        }
    }

    fun getNearestRestaurant(userLat: Double, userLng: Double): Restaurant? {
        return _restaurants.value
            .minByOrNull { restaurant ->
                restaurant.distanceFromUser // Supondo que a distância já está calculada
            }
    }

}
