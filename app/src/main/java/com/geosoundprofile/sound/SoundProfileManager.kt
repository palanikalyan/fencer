package com.geosoundprofile.sound

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.geosoundprofile.data.SoundMode

/**
 * Manages device sound profile (ringer mode) changes
 * Handles Silent, Vibrate, and Normal modes
 */
class SoundProfileManager(private val context: Context) {
    
    companion object {
        private const val TAG = "SoundProfileManager"
    }
    
    private val audioManager: AudioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    
    private val notificationManager: NotificationManager by lazy {
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    }
    
    /**
     * Check if Do Not Disturb access is granted
     * Required for changing ringer mode to SILENT on Android 6.0+
     */
    fun isNotificationPolicyAccessGranted(): Boolean {
        return notificationManager.isNotificationPolicyAccessGranted
    }
    
    /**
     * Open system settings to grant Do Not Disturb access
     */
    fun openNotificationPolicyAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
    
    /**
     * Get the current ringer mode
     */
    fun getCurrentRingerMode(): Int {
        return audioManager.ringerMode
    }
    
    /**
     * Get the current sound mode as SoundMode enum
     */
    fun getCurrentSoundMode(): SoundMode {
        return when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> SoundMode.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> SoundMode.VIBRATE
            AudioManager.RINGER_MODE_NORMAL -> SoundMode.NORMAL
            else -> SoundMode.NORMAL
        }
    }
    
    /**
     * Set the device sound mode
     * @param soundMode The desired sound mode
     * @return true if successful, false if failed (e.g., missing DND permission)
     */
    fun setSoundMode(soundMode: SoundMode): Boolean {
        Log.d(TAG, "Setting sound mode to: $soundMode")
        
        // Check DND access for SILENT mode
        if (soundMode == SoundMode.SILENT && !isNotificationPolicyAccessGranted()) {
            Log.e(TAG, "Do Not Disturb access not granted. Cannot set SILENT mode.")
            return false
        }
        
        return try {
            val ringerMode = when (soundMode) {
                SoundMode.SILENT -> AudioManager.RINGER_MODE_SILENT
                SoundMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                SoundMode.NORMAL -> AudioManager.RINGER_MODE_NORMAL
            }
            
            audioManager.ringerMode = ringerMode
            
            val actualMode = audioManager.ringerMode
            val success = actualMode == ringerMode
            
            if (success) {
                Log.d(TAG, "Sound mode set successfully to: $soundMode (ringerMode: $ringerMode)")
            } else {
                Log.w(TAG, "Sound mode may not have been set correctly. " +
                        "Expected: $ringerMode, Actual: $actualMode")
            }
            
            success
        } catch (e: SecurityException) {
            Log.e(TAG, "SecurityException when setting sound mode: ${e.message}")
            false
        } catch (e: Exception) {
            Log.e(TAG, "Exception when setting sound mode: ${e.message}")
            false
        }
    }
    
    /**
     * Set to silent mode
     */
    fun setSilent(): Boolean = setSoundMode(SoundMode.SILENT)
    
    /**
     * Set to vibrate mode
     */
    fun setVibrate(): Boolean = setSoundMode(SoundMode.VIBRATE)
    
    /**
     * Set to normal mode
     */
    fun setNormal(): Boolean = setSoundMode(SoundMode.NORMAL)
    
    /**
     * Get a human-readable description of the current mode
     */
    fun getCurrentModeDescription(): String {
        return when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            AudioManager.RINGER_MODE_NORMAL -> "Normal"
            else -> "Unknown"
        }
    }
    
    /**
     * Convert SoundMode to human-readable string
     */
    fun getSoundModeDescription(soundMode: SoundMode): String {
        return when (soundMode) {
            SoundMode.SILENT -> "Silent"
            SoundMode.VIBRATE -> "Vibrate"
            SoundMode.NORMAL -> "Normal"
        }
    }
}
