package com.geosoundprofile.util

import android.location.Location
import org.osmdroid.util.GeoPoint
import kotlin.math.*

/**
 * Utility class for location-related calculations
 */
object LocationUtils {
    
    private const val EARTH_RADIUS_METERS = 6371000.0
    
    /**
     * Calculate distance between two GeoPoint points in meters
     * Uses Haversine formula
     */
    fun calculateDistance(from: GeoPoint, to: GeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val deltaLat = Math.toRadians(to.latitude - from.latitude)
        val deltaLng = Math.toRadians(to.longitude - from.longitude)
        
        val a = sin(deltaLat / 2).pow(2) +
                cos(lat1) * cos(lat2) * sin(deltaLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return EARTH_RADIUS_METERS * c
    }
    
    /**
     * Calculate distance between two Location objects in meters
     */
    fun calculateDistance(from: Location, to: Location): Float {
        return from.distanceTo(to)
    }
    
    /**
     * Check if a point is within a circular region
     */
    fun isPointInCircle(point: GeoPoint, center: GeoPoint, radiusMeters: Double): Boolean {
        return calculateDistance(point, center) <= radiusMeters
    }
    
    /**
     * Format distance for display
     */
    fun formatDistance(meters: Float): String {
        return when {
            meters >= 1000 -> String.format("%.1f km", meters / 1000)
            meters >= 100 -> String.format("%.0f m", meters)
            else -> String.format("%.1f m", meters)
        }
    }
    
    /**
     * Format coordinates for display
     */
    fun formatCoordinates(latitude: Double, longitude: Double): String {
        return String.format("%.6f, %.6f", latitude, longitude)
    }
    
    /**
     * Convert Location to GeoPoint
     */
    fun locationToGeoPoint(location: Location): GeoPoint {
        return GeoPoint(location.latitude, location.longitude)
    }
    
    /**
     * Calculate appropriate zoom level for a given radius
     */
    fun getZoomLevelForRadius(radiusMeters: Float): Double {
        return when {
            radiusMeters <= 100 -> 18.0
            radiusMeters <= 250 -> 17.0
            radiusMeters <= 500 -> 16.0
            radiusMeters <= 1000 -> 15.0
            radiusMeters <= 2000 -> 14.0
            radiusMeters <= 3000 -> 13.0
            radiusMeters <= 5000 -> 12.0
            else -> 11.0
        }
    }
}
