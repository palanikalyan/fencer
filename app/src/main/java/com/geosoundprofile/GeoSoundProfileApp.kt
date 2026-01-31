package com.geosoundprofile

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import com.geosoundprofile.data.HotspotDatabase

/**
 * Application class for GeoSound Profile app
 * Initializes database and notification channels
 */
class GeoSoundProfileApp : Application() {
    
    companion object {
        private const val TAG = "GeoSoundProfileApp"
        const val NOTIFICATION_CHANNEL_ID = "geofence_transitions"
        const val NOTIFICATION_CHANNEL_NAME = "Geofence Transitions"
    }
    
    // Lazy initialization of database
    val database: HotspotDatabase by lazy {
        HotspotDatabase.getInstance(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Application started")
        
        // Create notification channels
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Channel for geofence transition notifications
            val transitionChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications when entering or exiting geofence areas"
                setShowBadge(true)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(transitionChannel)
            
            Log.d(TAG, "Notification channels created")
        }
    }
}
