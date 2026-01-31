package com.geosoundprofile.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.geosoundprofile.data.HotspotDatabase
import com.geosoundprofile.geofence.GeofenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver that re-registers all geofences when the device boots
 * This ensures geofences persist across device restarts
 */
class BootCompletedReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootCompletedReceiver"
    }
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON" -> {
                Log.d(TAG, "Boot completed, re-registering geofences")
                reRegisterGeofences(context)
            }
            else -> {
                Log.w(TAG, "Received unknown action: ${intent.action}")
            }
        }
    }
    
    private fun reRegisterGeofences(context: Context) {
        val pendingResult = goAsync()
        
        scope.launch {
            try {
                val geofenceManager = GeofenceManager(context)
                
                // Check if we have necessary permissions
                if (!geofenceManager.hasLocationPermission()) {
                    Log.w(TAG, "Location permission not granted, cannot register geofences")
                    pendingResult.finish()
                    return@launch
                }
                
                if (!geofenceManager.hasBackgroundLocationPermission()) {
                    Log.w(TAG, "Background location permission not granted, cannot register geofences")
                    pendingResult.finish()
                    return@launch
                }
                
                // Get all enabled hotspots from database
                val database = HotspotDatabase.getInstance(context)
                val enabledHotspots = database.hotspotDao().getEnabledHotspots()
                
                if (enabledHotspots.isEmpty()) {
                    Log.d(TAG, "No enabled hotspots to register")
                    pendingResult.finish()
                    return@launch
                }
                
                Log.d(TAG, "Re-registering ${enabledHotspots.size} geofences")
                
                // Register all enabled hotspots
                val result = geofenceManager.registerGeofences(enabledHotspots)
                
                result.fold(
                    onSuccess = {
                        Log.d(TAG, "Successfully re-registered ${enabledHotspots.size} geofences after boot")
                        // Start foreground service to maintain geofences
                        com.geosoundprofile.service.GeofenceService.startService(context)
                    },
                    onFailure = { e ->
                        Log.e(TAG, "Failed to re-register geofences after boot: ${e.message}")
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception during geofence re-registration: ${e.message}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
