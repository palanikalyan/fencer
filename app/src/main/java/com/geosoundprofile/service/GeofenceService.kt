package com.geosoundprofile.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.geosoundprofile.R
import com.geosoundprofile.data.HotspotDatabase
import com.geosoundprofile.geofence.GeofenceManager
import com.geosoundprofile.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground service for maintaining geofence monitoring
 * Ensures geofences continue working even when app is in background
 */
class GeofenceService : Service() {
    
    companion object {
        private const val TAG = "GeofenceService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "geofence_service_channel"
        
        const val ACTION_START_SERVICE = "com.geosoundprofile.ACTION_START_SERVICE"
        const val ACTION_STOP_SERVICE = "com.geosoundprofile.ACTION_STOP_SERVICE"
        const val ACTION_REFRESH_GEOFENCES = "com.geosoundprofile.ACTION_REFRESH_GEOFENCES"
        
        fun startService(context: Context) {
            val intent = Intent(context, GeofenceService::class.java).apply {
                action = ACTION_START_SERVICE
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stopService(context: Context) {
            val intent = Intent(context, GeofenceService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            context.startService(intent)
        }
        
        fun refreshGeofences(context: Context) {
            val intent = Intent(context, GeofenceService::class.java).apply {
                action = ACTION_REFRESH_GEOFENCES
            }
            context.startService(intent)
        }
    }
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var geofenceManager: GeofenceManager
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        geofenceManager = GeofenceManager(this)
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service started with action: ${intent?.action}")
        
        when (intent?.action) {
            ACTION_START_SERVICE -> {
                startForeground(NOTIFICATION_ID, createNotification())
                refreshGeofencesInternal()
            }
            ACTION_STOP_SERVICE -> {
                stopSelf()
            }
            ACTION_REFRESH_GEOFENCES -> {
                refreshGeofencesInternal()
            }
        }
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service destroyed")
        serviceScope.cancel()
    }
    
    private fun refreshGeofencesInternal() {
        serviceScope.launch {
            try {
                val database = HotspotDatabase.getInstance(applicationContext)
                val enabledHotspots = database.hotspotDao().getEnabledHotspots()
                
                Log.d(TAG, "Refreshing ${enabledHotspots.size} geofences")
                
                val result = geofenceManager.reRegisterAllGeofences(enabledHotspots)
                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Geofences refreshed successfully")
                        updateNotification(enabledHotspots.size)
                    },
                    onFailure = { e ->
                        Log.e(TAG, "Failed to refresh geofences: ${e.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception refreshing geofences: ${e.message}", e)
            }
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Geofence Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Maintains geofence monitoring for sound profile changes"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(activeGeofences: Int = 0): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GeoSound Profile Active")
            .setContentText("Monitoring $activeGeofences location${if (activeGeofences != 1) "s" else ""}")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
    
    private fun updateNotification(activeGeofences: Int) {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, createNotification(activeGeofences))
    }
}
