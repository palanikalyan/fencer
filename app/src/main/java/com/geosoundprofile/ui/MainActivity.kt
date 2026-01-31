package com.geosoundprofile.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.preference.PreferenceManager
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.geosoundprofile.R
import com.geosoundprofile.data.Hotspot
import com.geosoundprofile.data.SoundMode
import com.geosoundprofile.databinding.ActivityMainBinding
import com.geosoundprofile.service.GeofenceService
import com.geosoundprofile.sound.SoundProfileManager
import com.google.android.gms.location.*
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Main activity containing the OSMDroid map and hotspot list
 */
class MainActivity : AppCompatActivity() {
    
    companion object {
        private const val TAG = "MainActivity"
        private const val DEFAULT_ZOOM = 15.0
        private const val LOCATION_ZOOM = 17.0
    }
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: HotspotViewModel by viewModels()
    private lateinit var soundManager: SoundProfileManager
    
    private lateinit var mapView: MapView
    private lateinit var hotspotAdapter: HotspotAdapter
    
    // Location
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var myLocationOverlay: MyLocationNewOverlay? = null
    private var currentLocation: GeoPoint? = null
    
    // UI State
    private var isHotspotListExpanded = true
    
    // Permission launchers
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseLocationGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (fineLocationGranted || coarseLocationGranted) {
            Log.d(TAG, "Location permission granted")
            enableMyLocation()
            requestBackgroundLocationPermission()
        } else {
            showPermissionDeniedMessage("Location permission is required for geofencing")
        }
    }
    
    private val backgroundLocationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Background location permission granted")
            startGeofenceService()
        } else {
            showPermissionDeniedMessage("Background location is required for geofences to work when the app is closed")
        }
    }
    
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Notification permission granted")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize OSMDroid configuration
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        Configuration.getInstance().userAgentValue = packageName
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        soundManager = SoundProfileManager(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        
        setupMap()
        setupRecyclerView()
        setupButtons()
        observeHotspots()
        
        // Request permissions
        checkAndRequestPermissions()
    }
    
    private fun setupMap() {
        mapView = binding.mapView
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        
        // Set default position (will be updated when location is available)
        val defaultLocation = GeoPoint(37.7749, -122.4194) // San Francisco as default
        mapView.controller.setZoom(DEFAULT_ZOOM)
        mapView.controller.setCenter(defaultLocation)
        
        // Add my location overlay
        val locationProvider = GpsMyLocationProvider(this)
        myLocationOverlay = MyLocationNewOverlay(locationProvider, mapView).apply {
            enableMyLocation()
            enableFollowLocation()
        }
        mapView.overlays.add(myLocationOverlay)
        
        // Map long press to add hotspot
        val mapEventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean = false
            
            override fun longPressHelper(p: GeoPoint): Boolean {
                showAddHotspotDialog(p)
                return true
            }
        }
        mapView.overlays.add(0, MapEventsOverlay(mapEventsReceiver))
    }
    
    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        if (!hasLocationPermission()) return
        
        myLocationOverlay?.enableMyLocation()
        
        // Get current location
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                currentLocation = GeoPoint(it.latitude, it.longitude)
                mapView.controller.animateTo(currentLocation, LOCATION_ZOOM, 1000L)
            }
        }
        
        // Also request location updates for better accuracy
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(5000)
            .setMaxUpdates(1)
            .build()
        
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.lastLocation?.let { location ->
                        currentLocation = GeoPoint(location.latitude, location.longitude)
                        mapView.controller.animateTo(currentLocation, LOCATION_ZOOM, 1000L)
                        fusedLocationClient.removeLocationUpdates(this)
                    }
                }
            },
            Looper.getMainLooper()
        )
    }
    
    private fun setupRecyclerView() {
        hotspotAdapter = HotspotAdapter(
            onItemClick = { hotspot -> 
                // Zoom to hotspot on map
                val position = GeoPoint(hotspot.latitude, hotspot.longitude)
                mapView.controller.animateTo(position, LOCATION_ZOOM, 500L)
                showEditHotspotDialog(hotspot) 
            },
            onDeleteClick = { hotspot -> showDeleteConfirmation(hotspot) },
            onEnabledChanged = { hotspot, _ -> 
                viewModel.toggleHotspotEnabled(hotspot) 
            }
        )
        
        binding.recyclerViewHotspots.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = hotspotAdapter
            
            // Add item animation
            itemAnimator?.apply {
                addDuration = 300
                removeDuration = 300
            }
        }
    }
    
    private fun setupButtons() {
        // Add hotspot FAB
        binding.addHotspotFab.setOnClickListener {
            showAddHotspotInstructions()
        }
        
        // My location FAB
        binding.myLocationFab.setOnClickListener {
            goToMyLocation()
        }
        
        // Collapse/Expand FAB
        binding.collapseFab.setOnClickListener {
            toggleHotspotList()
        }
    }
    
    private fun goToMyLocation() {
        if (!hasLocationPermission()) {
            requestLocationPermission()
            return
        }
        
        currentLocation?.let { location ->
            mapView.controller.animateTo(location, LOCATION_ZOOM, 500L)
        } ?: run {
            Snackbar.make(binding.root, "Getting your location...", Snackbar.LENGTH_SHORT).show()
            enableMyLocation()
        }
    }
    
    private fun toggleHotspotList() {
        isHotspotListExpanded = !isHotspotListExpanded
        
        if (isHotspotListExpanded) {
            binding.cardHotspotContainer.visibility = View.VISIBLE
            binding.collapseFab.setImageResource(R.drawable.ic_expand_more)
        } else {
            binding.cardHotspotContainer.visibility = View.GONE
            binding.collapseFab.setImageResource(R.drawable.ic_expand_less)
        }
    }
    
    private fun observeHotspots() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allHotspots.collect { hotspots ->
                    hotspotAdapter.submitList(hotspots)
                    updateEmptyState(hotspots.isEmpty())
                    updateHotspotCount(hotspots.size)
                    updateMapOverlays(hotspots)
                }
            }
        }
    }
    
    private fun updateMapOverlays(hotspots: List<Hotspot>) {
        // Clear existing hotspot overlays (keep location overlay and map events overlay)
        val overlaysToRemove = mapView.overlays.filterIsInstance<Marker>() + 
                               mapView.overlays.filterIsInstance<Polygon>()
        mapView.overlays.removeAll(overlaysToRemove.toSet())
        
        // Add markers and circles for each hotspot
        hotspots.forEach { hotspot ->
            // Add geofence circle
            val circle = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(
                    GeoPoint(hotspot.latitude, hotspot.longitude),
                    hotspot.radiusMeters.toDouble()
                )
                fillPaint.color = if (hotspot.isEnabled) {
                    Color.parseColor("#336366F1")
                } else {
                    Color.parseColor("#22888888")
                }
                outlinePaint.color = if (hotspot.isEnabled) {
                    Color.parseColor("#6366F1")
                } else {
                    Color.parseColor("#888888")
                }
                outlinePaint.strokeWidth = 3f
            }
            mapView.overlays.add(circle)
            
            // Add marker
            val marker = Marker(mapView).apply {
                position = GeoPoint(hotspot.latitude, hotspot.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = hotspot.name
                snippet = "${getSoundModeEmoji(hotspot.enterSoundMode)} Enter → ${getSoundModeEmoji(hotspot.exitSoundMode)} Exit"
                alpha = if (hotspot.isEnabled) 1.0f else 0.5f
                
                setOnMarkerClickListener { _, _ ->
                    showEditHotspotDialog(hotspot)
                    true
                }
            }
            mapView.overlays.add(marker)
        }
        
        mapView.invalidate()
    }
    
    private fun getSoundModeEmoji(mode: SoundMode): String {
        return when (mode) {
            SoundMode.SILENT -> "🔇"
            SoundMode.VIBRATE -> "📳"
            SoundMode.NORMAL -> "🔔"
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.layoutEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewHotspots.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    private fun updateHotspotCount(count: Int) {
        binding.textHotspotCount.text = when (count) {
            0 -> ""
            1 -> "1 hotspot"
            else -> "$count hotspots"
        }
    }
    
    private fun showAddHotspotInstructions() {
        // If we have current location, offer to add at current location
        currentLocation?.let { location ->
            AlertDialog.Builder(this)
                .setTitle("Add Hotspot")
                .setMessage("Choose how to add a new hotspot:")
                .setPositiveButton("📍 At My Location") { _, _ ->
                    showAddHotspotDialog(location)
                }
                .setNegativeButton("🗺️ Pick on Map") { _, _ ->
                    Snackbar.make(binding.root, "Long press on the map to select location", Snackbar.LENGTH_LONG).show()
                }
                .setNeutralButton("Cancel", null)
                .show()
        } ?: run {
            AlertDialog.Builder(this)
                .setTitle("Add Hotspot")
                .setMessage("Long press anywhere on the map to add a new hotspot at that location.")
                .setPositiveButton("OK", null)
                .show()
        }
    }
    
    private fun showAddHotspotDialog(location: GeoPoint) {
        val dialog = HotspotDialogFragment.newInstance(location.latitude, location.longitude)
        dialog.setOnSaveListener { hotspot ->
            viewModel.addHotspot(
                hotspot.name,
                hotspot.latitude,
                hotspot.longitude,
                hotspot.radiusMeters,
                hotspot.enterSoundMode,
                hotspot.exitSoundMode
            )
            // Zoom to new hotspot
            mapView.controller.animateTo(GeoPoint(hotspot.latitude, hotspot.longitude), LOCATION_ZOOM, 500L)
        }
        dialog.show(supportFragmentManager, "add_hotspot")
    }
    
    private fun showEditHotspotDialog(hotspot: Hotspot) {
        val dialog = HotspotDialogFragment.newInstance(hotspot)
        dialog.setOnSaveListener { updated ->
            viewModel.updateHotspot(updated)
        }
        dialog.show(supportFragmentManager, "edit_hotspot")
    }
    
    private fun showDeleteConfirmation(hotspot: Hotspot) {
        AlertDialog.Builder(this)
            .setTitle("Delete Hotspot")
            .setMessage("Are you sure you want to delete '${hotspot.name}'?\n\nThis will remove the geofence and its sound rules.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteHotspot(hotspot)
            }
            .setNegativeButton("Cancel", null)
            .setIcon(R.drawable.ic_delete)
            .show()
    }
    
    // Permission handling
    
    private fun checkAndRequestPermissions() {
        // Check notification policy access for DND
        if (!soundManager.isNotificationPolicyAccessGranted()) {
            showDndPermissionDialog()
        }
        
        // Check location permissions
        if (!hasLocationPermission()) {
            requestLocationPermission()
        } else {
            enableMyLocation()
            if (!hasBackgroundLocationPermission()) {
                requestBackgroundLocationPermission()
            } else {
                startGeofenceService()
            }
        }
        
        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun hasBackgroundLocationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
    
    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
    
    private fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            AlertDialog.Builder(this)
                .setTitle("Background Location Required")
                .setMessage("This app needs background location access to change your sound profile automatically when you enter or exit hotspot areas, even when the app is closed.\n\nPlease select 'Allow all the time' on the next screen.")
                .setPositiveButton("Continue") { _, _ ->
                    backgroundLocationPermissionLauncher.launch(
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION
                    )
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
    
    private fun showDndPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle("Do Not Disturb Access")
            .setMessage("This app needs 'Do Not Disturb' access to change your phone to Silent mode.\n\nPlease enable it in the settings.")
            .setPositiveButton("Open Settings") { _, _ ->
                startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
            }
            .setNegativeButton("Later", null)
            .show()
    }
    
    private fun showPermissionDeniedMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setAction("Settings") {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", packageName, null)
                })
            }
            .show()
    }
    
    private fun startGeofenceService() {
        GeofenceService.startService(this)
    }
    
    override fun onResume() {
        super.onResume()
        mapView.onResume()
        myLocationOverlay?.enableMyLocation()
        
        // Refresh geofences when returning to app
        if (hasLocationPermission() && hasBackgroundLocationPermission()) {
            viewModel.refreshAllGeofences()
        }
    }
    
    override fun onPause() {
        super.onPause()
        mapView.onPause()
        myLocationOverlay?.disableMyLocation()
    }
}
