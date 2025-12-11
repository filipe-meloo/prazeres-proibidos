package com.example.cmu_tp_8210187.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class LocationService() {
    fun calculateDistance(
        userLat: Double,
        userLng: Double,
        restaurantLat: Double,
        restaurantLng: Double
    ): Float {
        val earthRadius = 6371e3 // Raio da Terra em metros

        val dLat = Math.toRadians(restaurantLat - userLat)
        val dLng = Math.toRadians(restaurantLng - userLng)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(userLat)) * cos(Math.toRadians(restaurantLat)) *
                sin(dLng / 2) * sin(dLng / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return (earthRadius * c).toFloat()
    }
}

@Composable
fun GetUserLocation(onLocationObtained: (Double, Double) -> Unit) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            fetchLocation(fusedLocationClient, context, onLocationObtained)
        } else {
            Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        val fineLocationPermission = Manifest.permission.ACCESS_FINE_LOCATION
        val permissionStatus = ContextCompat.checkSelfPermission(context, fineLocationPermission)

        if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
            fetchLocation(fusedLocationClient, context, onLocationObtained)
        } else {
            locationPermissionLauncher.launch(fineLocationPermission)
        }
    }
}

private fun fetchLocation(
    fusedLocationClient: FusedLocationProviderClient,
    context: Context,
    onLocationObtained: (Double, Double) -> Unit
) {
    Log.d("GetUserLocation", "Iniciando obtenção de localização...")

    try {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                Log.d("GetUserLocation", "Localização obtida: ${location.latitude}, ${location.longitude}")
                onLocationObtained(location.latitude, location.longitude)
            } else {
                Log.e("GetUserLocation", "Localização nula - solicitando atualização...")
                requestFreshLocation(fusedLocationClient, context, onLocationObtained)
            }
        }
    } catch (e: SecurityException) {
        Log.e("GetUserLocation", "Erro de segurança: ${e.message}")
        Toast.makeText(context, "Permission error", Toast.LENGTH_SHORT).show()
    }
}

private fun requestFreshLocation(
    fusedLocationClient: FusedLocationProviderClient,
    context: Context,
    onLocationObtained: (Double, Double) -> Unit
) {
    val locationRequest = LocationRequest.create().apply {
        priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        interval = 10000
        fastestInterval = 5000
        numUpdates = 1
    }

    try {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let {
                        onLocationObtained(it.latitude, it.longitude)
                    }
                    fusedLocationClient.removeLocationUpdates(this)
                }
            },
            Looper.getMainLooper()
        )
    } catch (e: SecurityException) {
        Log.e("GetUserLocation", "Erro de segurança na atualização: ${e.message}")
    }
}
