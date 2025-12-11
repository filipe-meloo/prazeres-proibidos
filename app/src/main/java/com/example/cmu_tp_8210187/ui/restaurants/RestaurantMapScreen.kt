package com.example.cmu_tp_8210187.ui.restaurants

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.cmu_tp_8210187.R
import com.example.cmu_tp_8210187.data.models.restaurant.Location
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.example.cmu_tp_8210187.ui.AppScaffold
import com.example.cmu_tp_8210187.utils.AppConfig
import com.example.cmu_tp_8210187.utils.GetUserLocation
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModel
import com.example.cmu_tp_8210187.viewmodel.RestaurantsViewModelFactory
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RestaurantsMapScreen(
    navController: NavController,
    restaurantRepository: RestaurantRepository,
) {
    val viewModel: RestaurantsViewModel = viewModel(
        factory = RestaurantsViewModelFactory(restaurantRepository)
    )

    val context = LocalContext.current
    val locationPermissionState = rememberPermissionState(
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    val location = remember { mutableStateOf(Location(0.0, 0.0)) }

    if (locationPermissionState.status.isGranted) {
        GetUserLocation { latitude, longitude ->
            location.value = Location(latitude, longitude)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(location.value.lat.toDouble(), location.value.lng.toDouble()),
            14f
        )
    }

    LaunchedEffect(Unit) {
        viewModel.fetchNearbyRestaurants(
            latitude = location.value.lat.toDouble(),
            longitude = location.value.lng,
            apiKey = AppConfig.getApiKey(context)
        )
    }

    val restaurants by viewModel.restaurants.collectAsState()

    AppScaffold(navController = navController, title = stringResource(R.string.maps_screen_title), drawerGesturesEnabled = false ) { innerPadding ->

        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(mapType = MapType.NORMAL),
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {

                restaurants.forEach { restaurant ->
                    Marker(
                        state = MarkerState(position = LatLng(restaurant.lat, restaurant.lng)),
                        title = restaurant.name,
                        snippet = restaurant.address,
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)
                    ) {
                        navController.navigate("restaurantDetail/${restaurant.id}")
                    }
                }
            }

        }

    }
}