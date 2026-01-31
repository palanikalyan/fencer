package com.geosoundprofile.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.geosoundprofile.data.Hotspot
import com.geosoundprofile.data.HotspotDatabase
import com.geosoundprofile.data.HotspotRepository
import com.geosoundprofile.data.SoundMode
import com.geosoundprofile.geofence.GeofenceManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for managing hotspots and geofences
 */
class HotspotViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = HotspotDatabase.getInstance(application)
    private val repository = HotspotRepository(database.hotspotDao())
    private val geofenceManager = GeofenceManager(application)
    
    // All hotspots as StateFlow
    val allHotspots: StateFlow<List<Hotspot>> = repository.allHotspots
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    // Operation result for UI feedback
    private val _operationResult = MutableLiveData<OperationResult>()
    val operationResult: LiveData<OperationResult> = _operationResult
    
    // Selected hotspot for editing
    private val _selectedHotspot = MutableLiveData<Hotspot?>()
    val selectedHotspot: LiveData<Hotspot?> = _selectedHotspot
    
    /**
     * Add a new hotspot and register its geofence
     */
    fun addHotspot(
        name: String,
        latitude: Double,
        longitude: Double,
        radiusMeters: Float,
        enterSoundMode: SoundMode,
        exitSoundMode: SoundMode
    ) {
        viewModelScope.launch {
            try {
                val hotspot = Hotspot(
                    name = name,
                    latitude = latitude,
                    longitude = longitude,
                    radiusMeters = radiusMeters,
                    enterSoundMode = enterSoundMode,
                    exitSoundMode = exitSoundMode,
                    isEnabled = true
                )
                
                val id = repository.insertHotspot(hotspot)
                val savedHotspot = hotspot.copy(id = id)
                
                // Register geofence
                val result = geofenceManager.registerGeofence(savedHotspot)
                result.fold(
                    onSuccess = {
                        _operationResult.postValue(
                            OperationResult.Success("Hotspot '$name' added successfully")
                        )
                    },
                    onFailure = { e ->
                        _operationResult.postValue(
                            OperationResult.Error("Hotspot saved but geofence registration failed: ${e.message}")
                        )
                    }
                )
            } catch (e: Exception) {
                _operationResult.postValue(
                    OperationResult.Error("Failed to add hotspot: ${e.message}")
                )
            }
        }
    }
    
    /**
     * Update an existing hotspot
     */
    fun updateHotspot(hotspot: Hotspot) {
        viewModelScope.launch {
            try {
                repository.updateHotspot(hotspot)
                
                // Re-register geofence with updated parameters
                geofenceManager.removeGeofence(hotspot)
                if (hotspot.isEnabled) {
                    geofenceManager.registerGeofence(hotspot)
                }
                
                _operationResult.postValue(
                    OperationResult.Success("Hotspot '${hotspot.name}' updated")
                )
            } catch (e: Exception) {
                _operationResult.postValue(
                    OperationResult.Error("Failed to update hotspot: ${e.message}")
                )
            }
        }
    }
    
    /**
     * Delete a hotspot and remove its geofence
     */
    fun deleteHotspot(hotspot: Hotspot) {
        viewModelScope.launch {
            try {
                // Remove geofence first
                geofenceManager.removeGeofence(hotspot)
                
                // Delete from database
                repository.deleteHotspot(hotspot)
                
                _operationResult.postValue(
                    OperationResult.Success("Hotspot '${hotspot.name}' deleted")
                )
            } catch (e: Exception) {
                _operationResult.postValue(
                    OperationResult.Error("Failed to delete hotspot: ${e.message}")
                )
            }
        }
    }
    
    /**
     * Toggle hotspot enabled state
     */
    fun toggleHotspotEnabled(hotspot: Hotspot) {
        viewModelScope.launch {
            try {
                val newEnabledState = !hotspot.isEnabled
                repository.setHotspotEnabled(hotspot.id, newEnabledState)
                
                if (newEnabledState) {
                    geofenceManager.registerGeofence(hotspot.copy(isEnabled = true))
                } else {
                    geofenceManager.removeGeofence(hotspot)
                }
                
                val statusText = if (newEnabledState) "enabled" else "disabled"
                _operationResult.postValue(
                    OperationResult.Success("Hotspot '${hotspot.name}' $statusText")
                )
            } catch (e: Exception) {
                _operationResult.postValue(
                    OperationResult.Error("Failed to toggle hotspot: ${e.message}")
                )
            }
        }
    }
    
    /**
     * Select a hotspot for editing
     */
    fun selectHotspot(hotspot: Hotspot?) {
        _selectedHotspot.value = hotspot
    }
    
    /**
     * Refresh all geofences (re-register all enabled hotspots)
     */
    fun refreshAllGeofences() {
        viewModelScope.launch {
            try {
                val enabledHotspots = repository.getEnabledHotspotsList()
                val result = geofenceManager.reRegisterAllGeofences(enabledHotspots)
                
                result.fold(
                    onSuccess = {
                        _operationResult.postValue(
                            OperationResult.Success("Refreshed ${enabledHotspots.size} geofences")
                        )
                    },
                    onFailure = { e ->
                        _operationResult.postValue(
                            OperationResult.Error("Failed to refresh geofences: ${e.message}")
                        )
                    }
                )
            } catch (e: Exception) {
                _operationResult.postValue(
                    OperationResult.Error("Failed to refresh geofences: ${e.message}")
                )
            }
        }
    }
    
    /**
     * Clear operation result after it's been handled
     */
    fun clearOperationResult() {
        _operationResult.value = null
    }
    
    /**
     * Sealed class for operation results
     */
    sealed class OperationResult {
        data class Success(val message: String) : OperationResult()
        data class Error(val message: String) : OperationResult()
    }
}
