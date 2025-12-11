package com.example.cmu_tp_8210187.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cmu_tp_8210187.data.enums.ReviewFilter
import com.example.cmu_tp_8210187.data.models.review.Review
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ReviewViewModel (
    private val restaurantId: Int
): ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val reviewsCollection = db.collection("reviews")

    private val restaurantsCollection = db.collection("restaurants")

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews

    private val _selectedFilter = MutableStateFlow(ReviewFilter.MOST_RECENT)
    val selectedFilter: StateFlow<ReviewFilter> = _selectedFilter

    private val _averageRating = MutableStateFlow<Float>(0f)
    val averageRating: StateFlow<Float> = _averageRating

    val filteredReviews: StateFlow<List<Review>> = combine(
        _selectedFilter,
        _reviews
    ) { filter, reviews ->
        when (filter) {
            ReviewFilter.MOST_RECENT -> reviews.sortedByDescending { it.timestamp }
            ReviewFilter.HIGHEST_RATING -> reviews.sortedByDescending { it.rating }
            ReviewFilter.LOWEST_RATING -> reviews.sortedBy { it.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    private var snapshotListener: ListenerRegistration? = null

    init {
        fetchReviews()
    }

    override fun onCleared() {
        super.onCleared()
        snapshotListener?.remove()
    }

    fun setFilter(filter: ReviewFilter) {
        _selectedFilter.value = filter
    }

    fun addReview(review: Review) {
        viewModelScope.launch {
            try {
                reviewsCollection.add(review)
                    .addOnSuccessListener { Log.d(TAG, REVIEW_ADDED_MSG) }
                    .addOnFailureListener { e -> Log.e(TAG, "$REVIEW_ERROR_MSG ${e.message}") }

            } catch (e: Exception) {
                Log.e(TAG, "$REVIEW_ERROR_MSG ${e.message}")
            }
        }
    }

    fun fetchReviews() {
        snapshotListener = reviewsCollection
            .whereEqualTo("restaurantId", restaurantId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error retrieving reviews: ${error.message}")
                    return@addSnapshotListener
                }

                val reviewsList = mutableListOf<Review>()
                snapshot?.documents?.forEach { doc ->
                    val review = doc.toObject(Review::class.java)
                    review?.let { reviewsList.add(it) }
                }
                _reviews.value = reviewsList
                calculateAverageRating()
            }
    }

    fun calculateAverageRating() {
        viewModelScope.launch {
            val reviews = _reviews.value
            if (reviews.isNotEmpty()) {
                val average = reviews.sumOf { it.rating } / reviews.size
                _averageRating.value = average.toFloat()
            } else {
                _averageRating.value = 0f
            }
        }
    }


    companion object {
        private const val TAG = "ReviewViewModel"
        private const val REVIEW_ADDED_MSG = "Review added!"
        private const val REVIEW_ERROR_MSG = "Error adding review:"    }
}
