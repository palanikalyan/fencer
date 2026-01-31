package com.geosoundprofile.geofence

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.ActivityCompat
import com.geosoundprofile.data.Hotspot
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

/**
 * Manages geofence registration and removal using Google's Geofencing API
 */
class GeofenceManager(private val context: Context) {
    
    companion object {
        private const val TAG = "GeofenceManager"
        const val ACTION_GEOFENCE_EVENT = "com.geosoundprofile.ACTION_GEOFENCE_EVENT"
        
        // Geofence will never expire (persist until manually removed)
        private const val GEOFENCE_EXPIRATION_MS = Geofence.NEVER_EXPIRE
        
        // Loitering delay before DWELL is triggered (not used in this app)
        private const val GEOFENCE_LOITERING_DELAY_MS = 60000
        
        // Responsiveness - how quickly geofence events are delivered
        private const val GEOFENCE_NOTIFICATION_RESPONSIVENESS_MS = 0
    }
    
    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    
    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
            action = ACTION_GEOFENCE_EVENT
        }
        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }
    
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if background location permission is granted (Android 10+)
     */
    fun hasBackgroundLocationPermission(): Boolean {
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Not required for API < 29
        }
    }
    
    /**
     * Create a Geofence object from a Hotspot
     */
    private fun createGeofence(hotspot: Hotspot): Geofence {
        return Geofence.Builder()
            .setRequestId(hotspot.getGeofenceRequestId())
            .setCircularRegion(
                hotspot.latitude,
                hotspot.longitude,
                hotspot.radiusMeters
            )
            .setExpirationDuration(GEOFENCE_EXPIRATION_MS)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .setNotificationResponsiveness(GEOFENCE_NOTIFICATION_RESPONSIVENESS_MS)
            .build()
    }
    
    /**
     * Create a GeofencingRequest for a single geofence
     */
    private fun createGeofencingRequest(geofence: Geofence): GeofencingRequest {
        return GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()
    }
    
    /**
     * Create a GeofencingRequest for multiple geofences
     */
    private fun createGeofencingRequest(geofences: List<Geofence>): GeofencingRequest {
        return GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofences(geofences)
            .build()
    }
    
    /**
     * Register a single hotspot as a geofence
     */
    suspend fun registerGeofence(hotspot: Hotspot): Result<Unit> {
        if (!hasLocationPermission()) {
            return Result.failure(SecurityException("Location permission not granted"))
        }
        
        if (!hasBackgroundLocationPermission()) {
            return Result.failure(SecurityException("Background location permission not granted"))
        }
        
        return try {
            val geofence = createGeofence(hotspot)
            val request = createGeofencingRequest(geofence)
            
            geofencingClient.addGeofences(request, geofencePendingIntent).await()
            Log.d(TAG, "Geofence registered: ${hotspot.name} (${hotspot.getGeofenceRequestId()})")
            Result.success(Unit)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception when registering geofence: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register geofence: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Register multiple hotspots as geofences
     */
    suspend fun registerGeofences(hotspots: List<Hotspot>): Result<Unit> {
        if (hotspots.isEmpty()) {
            Log.d(TAG, "No hotspots to register")
            return Result.success(Unit)
        }
        
        if (!hasLocationPermission()) {
            return Result.failure(SecurityException("Location permission not granted"))
        }
        
        if (!hasBackgroundLocationPermission()) {
            return Result.failure(SecurityException("Background location permission not granted"))
        }
        
        return try {
            val geofences = hotspots.map { createGeofence(it) }
            val request = createGeofencingRequest(geofences)
            
            geofencingClient.addGeofences(request, geofencePendingIntent).await()
            Log.d(TAG, "Registered ${hotspots.size} geofences")
            Result.success(Unit)
        } catch (e: SecurityException) {
            Log.e(TAG, "Security exception when registering geofences: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register geofences: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Remove a specific geofence by hotspot
     */
    suspend fun removeGeofence(hotspot: Hotspot): Result<Unit> {
        return removeGeofence(hotspot.getGeofenceRequestId())
    }
    
    /**
     * Remove a specific geofence by request ID
     */
    suspend fun removeGeofence(requestId: String): Result<Unit> {
        return try {
            geofencingClient.removeGeofences(listOf(requestId)).await()
            Log.d(TAG, "Geofence removed: $requestId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to remove geofence: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Remove multiple geofences by request IDs
     */
    suspend fun removeGeofences(requestIds: List<String>): Result<Unit> {
        if (requestIds.isEmpty()) {
            return Result.success(Unit)
        }
        
        return try {
            geofencingClient.removeGeofences(requestIds).await()
            Log.d(TAG, "Removed ${requestIds.size} geofences")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to remove geofences: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Remove all geofences
     */
    suspend fun removeAllGeofences(): Result<Unit> {
        return try {
            geofencingClient.removeGeofences(geofencePendingIntent).await()
            Log.d(TAG, "All geofences removed")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to remove all geofences: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * Re-register all enabled hotspots (used after boot or permission changes)
     */
    suspend fun reRegisterAllGeofences(hotspots: List<Hotspot>): Result<Unit> {
        // First remove all existing geofences
        removeAllGeofences()
        
        // Then register all enabled hotspots
        val enabledHotspots = hotspots.filter { it.isEnabled }
        return registerGeofences(enabledHotspots)
    }
}
