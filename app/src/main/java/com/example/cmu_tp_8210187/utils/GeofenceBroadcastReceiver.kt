package com.example.cmu_tp_8210187.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.cmu_tp_8210187.MainActivity
import com.example.cmu_tp_8210187.R
import com.example.cmu_tp_8210187.data.DatabaseProvider
import com.example.cmu_tp_8210187.data.models.restaurant.Restaurant
import com.example.cmu_tp_8210187.data.repository.RestaurantRepository
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GeofenceBroadcastReceiver : BroadcastReceiver() {
    private val CHANNEL_ID = "geofence_notification"
    private val CHANNEL_NAME = "Geofence Notification"

    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        val triggeringGeofences = geofencingEvent?.triggeringGeofences

        triggeringGeofences?.forEach { geofence ->
            val restaurantId = geofence.requestId

            CoroutineScope(Dispatchers.IO).launch {
                val database = DatabaseProvider.getDatabase(context)
                val restaurantRepository = RestaurantRepository(database.restaurantDao())

                val restaurant = restaurantRepository.getRestaurantById(restaurantId.toInt())

                if (restaurant != null) {
                    withContext(Dispatchers.Main) {
                        showNotification(context, restaurant)
                    }
                }
            }
        }
    }

    private fun showNotification(context: Context, restaurant: Restaurant) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.rest)
            .setLargeIcon(BitmapFactory.decodeResource(context.resources, R.drawable.rest))
            .setContentTitle("You are close to ${restaurant.name}")
            .setContentText("You are less than 50 meters away from ${restaurant.name}")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            .build()

        notificationManager.notify(1, notification)
    }
}
