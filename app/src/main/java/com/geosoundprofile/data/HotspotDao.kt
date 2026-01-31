package com.geosoundprofile.data

import androidx.lifecycle.LiveData
import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Hotspot entities
 */
@Dao
interface HotspotDao {
    
    @Query("SELECT * FROM hotspots ORDER BY createdAt DESC")
    fun getAllHotspots(): Flow<List<Hotspot>>
    
    @Query("SELECT * FROM hotspots ORDER BY createdAt DESC")
    fun getAllHotspotsLiveData(): LiveData<List<Hotspot>>
    
    @Query("SELECT * FROM hotspots WHERE isEnabled = 1")
    suspend fun getEnabledHotspots(): List<Hotspot>
    
    @Query("SELECT * FROM hotspots WHERE isEnabled = 1")
    fun getEnabledHotspotsFlow(): Flow<List<Hotspot>>
    
    @Query("SELECT * FROM hotspots WHERE id = :id")
    suspend fun getHotspotById(id: Long): Hotspot?
    
    @Query("SELECT * FROM hotspots WHERE id = :id")
    fun getHotspotByIdLiveData(id: Long): LiveData<Hotspot?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspot(hotspot: Hotspot): Long
    
    @Update
    suspend fun updateHotspot(hotspot: Hotspot)
    
    @Delete
    suspend fun deleteHotspot(hotspot: Hotspot)
    
    @Query("DELETE FROM hotspots WHERE id = :id")
    suspend fun deleteHotspotById(id: Long)
    
    @Query("UPDATE hotspots SET isEnabled = :isEnabled WHERE id = :id")
    suspend fun setHotspotEnabled(id: Long, isEnabled: Boolean)
    
    @Query("SELECT COUNT(*) FROM hotspots")
    suspend fun getHotspotCount(): Int
    
    @Query("SELECT COUNT(*) FROM hotspots WHERE isEnabled = 1")
    suspend fun getEnabledHotspotCount(): Int
}
