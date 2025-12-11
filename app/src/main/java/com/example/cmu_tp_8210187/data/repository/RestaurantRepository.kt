package com.example.cmu_tp_8210187.data.repository

import com.example.cmu_tp_8210187.data.models.restaurant.Restaurant
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantEntity
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantDao
import com.example.cmu_tp_8210187.data.models.restaurant.toEntity
import com.example.cmu_tp_8210187.data.models.restaurant.toModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class RestaurantRepository(
    private val restaurantDao: RestaurantDao // DAO do Room
) {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun syncRestaurantsFromFirestore() {
        try {
            val snapshot = firestore.collection("restaurants").get().await()
            val restaurants = snapshot.documents.mapNotNull { document ->
                document.toObject(RestaurantEntity::class.java)
            }
            restaurantDao.insertRestaurants(restaurants)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncRestaurantsToFirestore() {
        try {
            val restaurants = restaurantDao.getAllRestaurants()
            restaurants.forEach { restaurant ->
                firestore.collection("restaurants")
                    .document(restaurant.id.toString())
                    .set(restaurant)
                    .await()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getRestaurantById(id: Int): Restaurant? {
        val restaurantEntity = restaurantDao.getRestaurantById(id)
        return restaurantEntity?.toModel()
    }

    suspend fun addRestaurant(restaurant: Restaurant) {
        restaurantDao.insertRestaurant(restaurant.toEntity())
    }


}
