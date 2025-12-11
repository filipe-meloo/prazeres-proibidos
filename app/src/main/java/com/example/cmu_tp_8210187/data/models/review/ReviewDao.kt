package com.example.cmu_tp_8210187.data.models.review

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Query("SELECT * FROM reviews WHERE restaurantId = :restaurantId")
    suspend fun getReviewsForRestaurant(restaurantId: Int): List<ReviewEntity>

    @Query("SELECT * FROM reviews ORDER BY timestamp DESC")
    suspend fun getMostRecentReviews(): List<ReviewEntity>

    @Query("SELECT * FROM reviews ORDER BY rating DESC")
    suspend fun getHighestRatedReviews(): List<ReviewEntity>

    @Query("SELECT * FROM reviews ORDER BY rating ASC")
    suspend fun getLowestRatedReviews(): List<ReviewEntity>

    @Query("SELECT * FROM reviews")
    suspend fun getReviews(): List<ReviewEntity>
}
