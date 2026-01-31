# GeoSound Profile

A native Android app in Kotlin that automatically changes the phone's sound profile (Silent / Vibrate / Normal) based on user-defined geofence hotspots created on a map.

## Features

- **OpenStreetMap Interface**: Free, interactive map for creating and managing hotspots (no API key required!)
- **Geofence Hotspots**: Create multiple hotspots with customizable:
  - Location (by long-pressing on the map)
  - Radius (100m to 5km)
  - Sound mode when entering (Silent/Vibrate/Normal)
  - Sound mode when exiting (Silent/Vibrate/Normal)
- **Automatic Sound Profile Switching**: Uses Android's Geofencing API to trigger sound mode changes
- **Background Operation**: Works even when the app is closed or killed
- **Boot Persistence**: Re-registers geofences automatically after device restart
- **Room Database**: All hotspots stored locally for persistence
- **Battery Efficient**: Uses system geofencing instead of continuous GPS updates

## Requirements

- Android 8.0 (API 26) or higher
- Google Play Services (for Geofencing API only)
- Location permissions (fine and background)
- Do Not Disturb access (for Silent mode)

## Setup Instructions

### 1. Build the Project

No API keys required! The app uses OSMDroid with OpenStreetMap tiles which are completely free.

```bash
# Using Gradle wrapper
./gradlew assembleDebug

# Or in Android Studio
# Open the project and click "Run"
```

## Permissions Required

The app requires the following permissions:

| Permission | Purpose |
|------------|---------|
| `ACCESS_FINE_LOCATION` | Precise location for geofencing |
| `ACCESS_COARSE_LOCATION` | Approximate location |
| `ACCESS_BACKGROUND_LOCATION` | Location access when app is in background |
| `ACCESS_NOTIFICATION_POLICY` | Control Do Not Disturb for Silent mode |
| `RECEIVE_BOOT_COMPLETED` | Re-register geofences after reboot |
| `POST_NOTIFICATIONS` | Show service notification (Android 13+) |

## How to Use

1. **Grant Permissions**: On first launch, grant all requested permissions
2. **Enable DND Access**: When prompted, enable Do Not Disturb access in settings
3. **Add Hotspot**: Long-press on the map at the desired location
4. **Configure Hotspot**: 
   - Enter a name
   - Adjust the radius (100m - 5km)
   - Select sound mode for entering
   - Select sound mode for exiting
5. **Save**: The geofence is automatically registered
6. **Manage**: Toggle enable/disable or delete hotspots from the list

## Architecture

```
com.geosoundprofile/
├── GeoSoundProfileApp.kt       # Application class
├── data/
│   ├── Hotspot.kt              # Entity model
│   ├── HotspotDao.kt           # Data Access Object
│   ├── HotspotDatabase.kt      # Room Database
│   ├── HotspotRepository.kt    # Repository pattern
│   └── Converters.kt           # Type converters
├── geofence/
│   ├── GeofenceManager.kt      # Geofence registration
│   └── GeofenceBroadcastReceiver.kt # Transition handler
├── receiver/
│   └── BootCompletedReceiver.kt # Boot re-registration
├── service/
│   └── GeofenceService.kt      # Foreground service
├── sound/
│   └── SoundProfileManager.kt  # Audio control
├── ui/
│   ├── MainActivity.kt         # Main UI with map
│   ├── HotspotAdapter.kt       # RecyclerView adapter
│   ├── HotspotDialogFragment.kt # Create/Edit dialog
│   └── HotspotViewModel.kt     # ViewModel
└── util/
    ├── LocationUtils.kt        # Location calculations
    └── PermissionUtils.kt      # Permission helpers
```

## Technical Details

### Map
- Uses **OSMDroid** with OpenStreetMap tiles (completely free, no API key)
- Map tiles are cached locally for offline use

### Geofencing
- Uses Google's `GeofencingClient` for battery-efficient location monitoring
- Triggers on `GEOFENCE_TRANSITION_ENTER` and `GEOFENCE_TRANSITION_EXIT`
- Maximum 100 geofences per app (Android limit)

### Sound Mode Control
- Uses `AudioManager.setRingerMode()` for mode changes
- Requires Notification Policy access for Silent mode on Android 6.0+

### Persistence
- Room database for hotspot storage
- Geofences re-registered on boot via `BootCompletedReceiver`
- Foreground service maintains reliability

## Troubleshooting

### Geofences not triggering?
1. Ensure background location permission is set to "Allow all the time"
2. Disable battery optimization for the app
3. Ensure location services are enabled
4. Try increasing the radius (small radii may be less reliable)

### Can't set Silent mode?
1. Grant Do Not Disturb access in system settings
2. Go to Settings > Apps > GeoSound Profile > Notifications > Do Not Disturb access

### Geofences lost after reboot?
1. Ensure RECEIVE_BOOT_COMPLETED permission is granted
2. Check if the app is being killed by battery optimization

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.
