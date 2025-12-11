package com.example.cmu_tp_8210187.data.repository

import com.example.cmu_tp_8210187.data.enums.ReviewFilter
import com.example.cmu_tp_8210187.data.models.review.ReviewDao
import com.example.cmu_tp_8210187.data.models.review.ReviewEntity

class ReviewRepository(
    private val reviewDao: ReviewDao
) {
    suspend fun getReviewsByFilter(filter: ReviewFilter): List<ReviewEntity> {
        return when (filter) {
            ReviewFilter.MOST_RECENT -> reviewDao.getMostRecentReviews()
            ReviewFilter.HIGHEST_RATING -> reviewDao.getHighestRatedReviews()
            ReviewFilter.LOWEST_RATING -> reviewDao.getLowestRatedReviews()
        }
    }

    suspend fun getReviews(): List<ReviewEntity> {
        return reviewDao.getReviews()
    }
}
