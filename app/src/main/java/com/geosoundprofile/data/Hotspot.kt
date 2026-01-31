package com.geosoundprofile.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * Sound profile modes that can be set when entering/exiting a geofence
 */
enum class SoundMode {
    SILENT,    // Ringer mode silent
    VIBRATE,   // Ringer mode vibrate
    NORMAL     // Ringer mode normal (with sound)
}

/**
 * Entity representing a geofence hotspot with location, radius, and sound mode rules
 */
@Parcelize
@Entity(tableName = "hotspots")
data class Hotspot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val name: String,
    
    // Location coordinates
    val latitude: Double,
    val longitude: Double,
    
    // Radius in meters (100m - 5000m)
    val radiusMeters: Float,
    
    // Sound mode rules
    val enterSoundMode: SoundMode,
    val exitSoundMode: SoundMode,
    
    // Whether this hotspot is currently active/enabled
    val isEnabled: Boolean = true,
    
    // Timestamp for ordering
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    /**
     * Generate a unique geofence request ID for this hotspot
     */
    fun getGeofenceRequestId(): String = "geofence_hotspot_$id"
    
    companion object {
        const val MIN_RADIUS_METERS = 100f
        const val MAX_RADIUS_METERS = 5000f
        const val DEFAULT_RADIUS_METERS = 500f
    }
}
