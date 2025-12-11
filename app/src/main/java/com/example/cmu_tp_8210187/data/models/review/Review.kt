package com.example.cmu_tp_8210187.data.models.review

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.cmu_tp_8210187.data.models.restaurant.RestaurantEntity


data class Review(
    val id: Int,
    val restaurantId: Int,
    val userUid: String,
    val comment: String,
    val rating: Int,
    val timestamp: Long
) {
    constructor() : this(
        id = 0,
        restaurantId = 0,
        userUid = "",
        comment = "",
        rating = 0,
        timestamp = 0
    )
}

@Entity(
    tableName = "reviews",
    foreignKeys = [ForeignKey(
        entity = RestaurantEntity::class,
        parentColumns = ["id"],
        childColumns = ["restaurantId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val restaurantId: Int = 0,
    val userName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val timestamp: Long = 0
)

fun ReviewEntity.toModel(): Review {
    return Review(
        id = id,
        restaurantId = restaurantId,
        userUid = userName,
        comment = comment,
        rating = rating,
        timestamp = timestamp
    )
}
