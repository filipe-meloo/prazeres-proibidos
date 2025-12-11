package com.example.cmu_tp_8210187.ui

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cmu_tp_8210187.data.models.restaurant.Restaurant
import com.example.cmu_tp_8210187.data.models.review.Review
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.utils.AppConfig.getApiKey
import com.example.cmu_tp_8210187.utils.GetUserLocation
import com.example.cmu_tp_8210187.viewmodel.AuthViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModelFactory
import com.example.cmu_tp_8210187.viewmodel.ReviewViewModel
import com.example.cmu_tp_8210187.viewmodel.ReviewViewModelFactory
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ReviewScreen(
    navController: NavController,
    restaurantRepository: RestaurantRepository,
    restaurantId: Int? = null
) {
    val authViewModel = AuthViewModel()
    val context = LocalContext.current
    val viewModel: RestaurantsViewModel = viewModel(
        factory = RestaurantsViewModelFactory(restaurantRepository)
    )

    var isNearby by remember { mutableStateOf(false) }
    var restaurant by remember { mutableStateOf<Restaurant?>(null) }
    var userLat by remember { mutableStateOf(0.0) }
    var userLng by remember { mutableStateOf(0.0) }
    var locationObtained by remember { mutableStateOf(false) }

    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    if (locationPermissionState.status.isGranted) {
        GetUserLocation { lat, lng ->
            userLat = lat
            userLng = lng
            locationObtained = true
        }
    }

    val restaurants by viewModel.restaurants.collectAsState()

    LaunchedEffect(locationObtained) {
        if (locationObtained) {
            val apiKey = getApiKey(context)
            viewModel.fetchNearbyRestaurants(userLat, userLng, 5000, apiKey)
        }
    }

    LaunchedEffect(restaurants) {
        if (restaurants.isNotEmpty()) {
            if (restaurantId == null) {
                restaurant = restaurants.minByOrNull { it.distanceFromUser }
            } else {
                restaurant = restaurants.find { it.id == restaurantId }
            }
            if (restaurant != null && restaurant!!.distanceFromUser < 1000) {
                isNearby = true
            }
        }
    }

    var timerStarted by remember { mutableStateOf(false) }
    //var timeRemaining by remember { mutableIntStateOf(15 * 60) } // 15 minutos
    var timeRemaining by remember { mutableIntStateOf(1 * 10) }

    LaunchedEffect(isNearby) {
        if (isNearby && !timerStarted) {
            timerStarted = true
            while (timeRemaining > 0) {
                delay(1000) // Espera 1 segundo
                timeRemaining--
            }
        }
    }

    val userName = authViewModel.currentUser?.displayName

    val (rating, setRating) = remember { mutableStateOf(0) }
    val (comment, setComment) = remember { mutableStateOf("") }

    AppScaffold(navController = navController, title = "Leave a Review") { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                if (!isNearby) {
                    CircularProgressIndicator()
                } else if (timeRemaining > 0) {
                    Text("Please wait ${timeRemaining / 60} minutes and ${timeRemaining % 60} seconds to leave a review for ${restaurant?.name}.")
                } else {

                    val reviewViewModel: ReviewViewModel = viewModel(
                        factory = ReviewViewModelFactory(restaurant!!.id)
                    )

                    Text(
                        text = "User: $userName",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Restaurant: ${restaurant?.name}",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = "Rating:",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row {
                        (1..5).forEach { star ->
                            IconButton(onClick = { setRating(star) }) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star $star",
                                    tint = if (star <= rating) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }

                    TextField(
                        value = comment,
                        onValueChange = setComment,
                        label = { Text("Comment") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )

                    Button(
                        onClick = {

                            val review = Review(
                                id = 0,
                                restaurantId = restaurant?.id ?: 0,
                                userUid = userName ?: "",
                                comment = comment,
                                rating = rating,
                                timestamp = System.currentTimeMillis()
                            )

                            reviewViewModel.addReview(review)
                            navController.popBackStack()
                        },
                        enabled = rating > 0 && comment.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Submit Review")
                    }
                }
            }

        }

    }

}
