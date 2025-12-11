package com.example.cmu_tp_8210187.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantDao
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantEntity
import com.example.cmu_tp_8210187.data.models.review.ReviewDao
import com.example.cmu_tp_8210187.data.models.review.ReviewEntity

@Database(entities = [RestaurantEntity::class, ReviewEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun restaurantDao(): RestaurantDao
    abstract fun reviewDao(): ReviewDao
}
