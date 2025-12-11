package com.example.cmu_tp_8210187.ui

import android.Manifest
import android.util.Log
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.ui.restaurants.RestaurantCard
import com.example.cmu_tp_8210187.utils.LocationService
import com.example.cmu_tp_8210187.utils.AppConfig.getApiKey
import com.example.cmu_tp_8210187.utils.GetUserLocation
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModelFactory
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.example.cmu_tp_8210187.R
import com.example.cmu_tp_8210187.utils.GeofencingManager

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        navController = rememberNavController(),
        restaurantRepository = TODO()
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    restaurantRepository: RestaurantRepository
) {
    val viewModel: RestaurantsViewModel = viewModel(
        factory = RestaurantsViewModelFactory(restaurantRepository)
    )

    LaunchedEffect(Unit) {
        viewModel.syncDataFromFirestore()
    }

    val restaurants by viewModel.restaurants.collectAsState()
    val context = LocalContext.current

    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    if (locationPermissionState.status.isGranted) {
        GetUserLocation { latitude, longitude ->
            val apiKey = getApiKey(context)
            viewModel.fetchNearbyRestaurants(latitude, longitude, 5000, apiKey)
        }
    }

    /*

    GEOFENCING NAO FUNCIONA

    val geofencingManager = remember { GeofencingManager(context) }

    if (restaurants.isNotEmpty()) {
        geofencingManager.addGeofences(restaurants)
    } else {
        Log.w("Geofencing", "No restaurants available to add geofences")
    }
    */

    AppScaffold(navController = navController, title = stringResource(R.string.home_screen_title)) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {

            item() {
                var restaurant = restaurants.minByOrNull { it.distanceFromUser }

                if (restaurant != null) {
                    if (restaurant.distanceFromUser < 850) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                        Text(
                            text = "  " + stringResource(R.string.closest_restaurant),
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        RestaurantCard(restaurant, navController)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    }
                }
            }

            items(restaurants.sortedByDescending { it.rating }) { restaurant ->
                RestaurantCard(restaurant, navController)
            }
        }
    }
}
