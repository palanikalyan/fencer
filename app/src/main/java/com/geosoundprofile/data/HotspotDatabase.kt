package com.geosoundprofile.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room database for storing hotspot geofence data
 */
@Database(
    entities = [Hotspot::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HotspotDatabase : RoomDatabase() {
    
    abstract fun hotspotDao(): HotspotDao
    
    companion object {
        private const val DATABASE_NAME = "geosoundprofile_database"
        
        @Volatile
        private var INSTANCE: HotspotDatabase? = null
        
        fun getInstance(context: Context): HotspotDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HotspotDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
