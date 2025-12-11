package com.example.cmu_tp_8210187.data.enums

import com.example.cmu_tp_8210187.R

enum class ReviewFilter(
    val stringResourceId: Int
) {
    MOST_RECENT(R.string.recent),
    HIGHEST_RATING(R.string.highest_rating),
    LOWEST_RATING(R.string.lowest_rating);
}
