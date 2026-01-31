package com.geosoundprofile.data

import androidx.room.TypeConverter

/**
 * Type converters for Room to handle SoundMode enum
 */
class Converters {
    
    @TypeConverter
    fun fromSoundMode(soundMode: SoundMode): String {
        return soundMode.name
    }
    
    @TypeConverter
    fun toSoundMode(value: String): SoundMode {
        return try {
            SoundMode.valueOf(value)
        } catch (e: IllegalArgumentException) {
            SoundMode.NORMAL
        }
    }
}
