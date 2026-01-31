package com.geosoundprofile.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing hotspot data operations
 */
class HotspotRepository(private val hotspotDao: HotspotDao) {
    
    val allHotspots: Flow<List<Hotspot>> = hotspotDao.getAllHotspots()
    
    val enabledHotspots: Flow<List<Hotspot>> = hotspotDao.getEnabledHotspotsFlow()
    
    suspend fun getEnabledHotspotsList(): List<Hotspot> {
        return hotspotDao.getEnabledHotspots()
    }
    
    suspend fun getHotspotById(id: Long): Hotspot? {
        return hotspotDao.getHotspotById(id)
    }
    
    suspend fun insertHotspot(hotspot: Hotspot): Long {
        return hotspotDao.insertHotspot(hotspot)
    }
    
    suspend fun updateHotspot(hotspot: Hotspot) {
        hotspotDao.updateHotspot(hotspot)
    }
    
    suspend fun deleteHotspot(hotspot: Hotspot) {
        hotspotDao.deleteHotspot(hotspot)
    }
    
    suspend fun deleteHotspotById(id: Long) {
        hotspotDao.deleteHotspotById(id)
    }
    
    suspend fun setHotspotEnabled(id: Long, isEnabled: Boolean) {
        hotspotDao.setHotspotEnabled(id, isEnabled)
    }
    
    suspend fun getHotspotCount(): Int {
        return hotspotDao.getHotspotCount()
    }
    
    suspend fun getEnabledHotspotCount(): Int {
        return hotspotDao.getEnabledHotspotCount()
    }
}
