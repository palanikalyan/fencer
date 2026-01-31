package com.geosoundprofile.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.geosoundprofile.data.HotspotDatabase
import com.geosoundprofile.data.SoundMode
import com.geosoundprofile.sound.SoundProfileManager
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver that handles geofence transition events
 * Triggered when entering or exiting a registered geofence
 */
class GeofenceBroadcastReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "GeofenceReceiver"
    }
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Geofence event received")
        
        if (intent.action != GeofenceManager.ACTION_GEOFENCE_EVENT) {
            Log.w(TAG, "Unknown action: ${intent.action}")
            return
        }
        
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        
        if (geofencingEvent == null) {
            Log.e(TAG, "GeofencingEvent is null")
            return
        }
        
        if (geofencingEvent.hasError()) {
            val errorMessage = getErrorMessage(geofencingEvent.errorCode)
            Log.e(TAG, "Geofencing error: $errorMessage")
            return
        }
        
        val transitionType = geofencingEvent.geofenceTransition
        val triggeringGeofences = geofencingEvent.triggeringGeofences
        
        if (triggeringGeofences.isNullOrEmpty()) {
            Log.w(TAG, "No triggering geofences")
            return
        }
        
        Log.d(TAG, "Geofence transition: ${getTransitionString(transitionType)}")
        Log.d(TAG, "Triggering geofences: ${triggeringGeofences.map { it.requestId }}")
        
        // Process each triggered geofence
        val pendingResult = goAsync()
        scope.launch {
            try {
                processGeofenceTransition(context, transitionType, triggeringGeofences)
            } catch (e: Exception) {
                Log.e(TAG, "Error processing geofence transition", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
    
    private suspend fun processGeofenceTransition(
        context: Context,
        transitionType: Int,
        geofences: List<Geofence>
    ) {
        val database = HotspotDatabase.getInstance(context)
        val soundManager = SoundProfileManager(context)
        
        for (geofence in geofences) {
            val requestId = geofence.requestId
            Log.d(TAG, "Processing geofence: $requestId")
            
            // Extract hotspot ID from request ID (format: "geofence_hotspot_<id>")
            val hotspotId = extractHotspotId(requestId)
            if (hotspotId == null) {
                Log.w(TAG, "Could not extract hotspot ID from: $requestId")
                continue
            }
            
            // Get hotspot from database
            val hotspot = database.hotspotDao().getHotspotById(hotspotId)
            if (hotspot == null) {
                Log.w(TAG, "Hotspot not found for ID: $hotspotId")
                continue
            }
            
            if (!hotspot.isEnabled) {
                Log.d(TAG, "Hotspot is disabled: ${hotspot.name}")
                continue
            }
            
            // Determine the sound mode based on transition type
            val soundMode: SoundMode = when (transitionType) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> {
                    Log.d(TAG, "Entered geofence: ${hotspot.name}")
                    hotspot.enterSoundMode
                }
                Geofence.GEOFENCE_TRANSITION_EXIT -> {
                    Log.d(TAG, "Exited geofence: ${hotspot.name}")
                    hotspot.exitSoundMode
                }
                else -> {
                    Log.w(TAG, "Unknown transition type: $transitionType")
                    continue
                }
            }
            
            // Apply the sound mode
            Log.d(TAG, "Setting sound mode to: $soundMode")
            val success = soundManager.setSoundMode(soundMode)
            if (success) {
                Log.d(TAG, "Sound mode changed successfully to: $soundMode")
                // Show notification about the change
                showNotification(context, hotspot.name, transitionType, soundMode)
            } else {
                Log.e(TAG, "Failed to change sound mode to: $soundMode")
            }
        }
    }
    
    private fun showNotification(context: Context, hotspotName: String, transitionType: Int, soundMode: SoundMode) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        val transitionText = if (transitionType == Geofence.GEOFENCE_TRANSITION_ENTER) "Entered" else "Left"
        val modeEmoji = when (soundMode) {
            SoundMode.SILENT -> "🔇"
            SoundMode.VIBRATE -> "📳"
            SoundMode.NORMAL -> "🔔"
        }
        val modeText = when (soundMode) {
            SoundMode.SILENT -> "Silent"
            SoundMode.VIBRATE -> "Vibrate"
            SoundMode.NORMAL -> "Normal"
        }
        
        val notification = androidx.core.app.NotificationCompat.Builder(context, com.geosoundprofile.GeoSoundProfileApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(com.geosoundprofile.R.drawable.ic_notification)
            .setContentTitle("$transitionText $hotspotName")
            .setContentText("$modeEmoji Sound mode set to $modeText")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
    
    private fun extractHotspotId(requestId: String): Long? {
        return try {
            // Format: "geofence_hotspot_<id>"
            val prefix = "geofence_hotspot_"
            if (requestId.startsWith(prefix)) {
                requestId.removePrefix(prefix).toLongOrNull()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error extracting hotspot ID from: $requestId", e)
            null
        }
    }
    
    private fun getTransitionString(transitionType: Int): String {
        return when (transitionType) {
            Geofence.GEOFENCE_TRANSITION_ENTER -> "ENTER"
            Geofence.GEOFENCE_TRANSITION_EXIT -> "EXIT"
            Geofence.GEOFENCE_TRANSITION_DWELL -> "DWELL"
            else -> "UNKNOWN ($transitionType)"
        }
    }
    
    private fun getErrorMessage(errorCode: Int): String {
        return when (errorCode) {
            GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE -> 
                "Geofence not available. Location services may be disabled."
            GeofenceStatusCodes.GEOFENCE_TOO_MANY_GEOFENCES -> 
                "Too many geofences registered."
            GeofenceStatusCodes.GEOFENCE_TOO_MANY_PENDING_INTENTS -> 
                "Too many pending intents."
            GeofenceStatusCodes.GEOFENCE_INSUFFICIENT_LOCATION_PERMISSION ->
                "Insufficient location permission."
            else -> "Unknown geofence error: $errorCode"
        }
    }
}
