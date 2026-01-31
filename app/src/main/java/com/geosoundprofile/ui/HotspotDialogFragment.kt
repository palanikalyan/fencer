package com.geosoundprofile.ui

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.geosoundprofile.R
import com.geosoundprofile.data.Hotspot
import com.geosoundprofile.data.SoundMode
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText

class HotspotDialogFragment : DialogFragment() {

    private var hotspot: Hotspot? = null
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var onSaveListener: ((Hotspot) -> Unit)? = null

    private lateinit var dialogTitle: TextView
    private lateinit var nameInput: TextInputEditText
    private lateinit var radiusInput: TextInputEditText
    private lateinit var radiusSlider: Slider
    private lateinit var enterModeChipGroup: ChipGroup
    private lateinit var exitModeChipGroup: ChipGroup
    private lateinit var enterSilentChip: Chip
    private lateinit var enterVibrateChip: Chip
    private lateinit var enterNormalChip: Chip
    private lateinit var exitSilentChip: Chip
    private lateinit var exitVibrateChip: Chip
    private lateinit var exitNormalChip: Chip
    private lateinit var cancelButton: MaterialButton
    private lateinit var saveButton: MaterialButton

    companion object {
        private const val ARG_HOTSPOT = "hotspot"
        private const val ARG_LATITUDE = "latitude"
        private const val ARG_LONGITUDE = "longitude"

        fun newInstance(latitude: Double, longitude: Double): HotspotDialogFragment {
            return HotspotDialogFragment().apply {
                arguments = Bundle().apply {
                    putDouble(ARG_LATITUDE, latitude)
                    putDouble(ARG_LONGITUDE, longitude)
                }
            }
        }

        fun newInstance(hotspot: Hotspot): HotspotDialogFragment {
            return HotspotDialogFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_HOTSPOT, hotspot)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("DEPRECATION")
            hotspot = it.getParcelable(ARG_HOTSPOT)
            latitude = it.getDouble(ARG_LATITUDE, 0.0)
            longitude = it.getDouble(ARG_LONGITUDE, 0.0)
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_hotspot, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initViews(view)
        setupSlider()
        setupChipGroups()
        populateData()
        setupButtons()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                (resources.displayMetrics.widthPixels * 0.92).toInt(),
                WindowManager.LayoutParams.WRAP_CONTENT
            )
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    private fun initViews(view: View) {
        dialogTitle = view.findViewById(R.id.dialog_title)
        nameInput = view.findViewById(R.id.hotspot_name_input)
        radiusInput = view.findViewById(R.id.hotspot_radius_input)
        radiusSlider = view.findViewById(R.id.radius_slider)
        enterModeChipGroup = view.findViewById(R.id.enter_mode_chip_group)
        exitModeChipGroup = view.findViewById(R.id.exit_mode_chip_group)
        enterSilentChip = view.findViewById(R.id.enter_silent_chip)
        enterVibrateChip = view.findViewById(R.id.enter_vibrate_chip)
        enterNormalChip = view.findViewById(R.id.enter_normal_chip)
        exitSilentChip = view.findViewById(R.id.exit_silent_chip)
        exitVibrateChip = view.findViewById(R.id.exit_vibrate_chip)
        exitNormalChip = view.findViewById(R.id.exit_normal_chip)
        cancelButton = view.findViewById(R.id.cancel_button)
        saveButton = view.findViewById(R.id.save_button)
    }

    private fun setupSlider() {
        radiusSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                radiusInput.setText(value.toInt().toString())
            }
        }

        radiusInput.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val radius = radiusInput.text.toString().toFloatOrNull() ?: 100f
                val clampedRadius = radius.coerceIn(50f, 1000f)
                radiusSlider.value = clampedRadius
                radiusInput.setText(clampedRadius.toInt().toString())
            }
        }
    }

    private fun setupChipGroups() {
        // Chip groups are already set up with singleSelection in XML
        // Default selections
        enterSilentChip.isChecked = true
        exitNormalChip.isChecked = true
    }

    private fun populateData() {
        hotspot?.let { h ->
            dialogTitle.text = getString(R.string.edit_hotspot)
            nameInput.setText(h.name)
            radiusInput.setText(h.radiusMeters.toInt().toString())
            radiusSlider.value = h.radiusMeters.coerceIn(50f, 1000f)
            latitude = h.latitude
            longitude = h.longitude

            // Set enter mode chip
            when (h.enterSoundMode) {
                SoundMode.SILENT -> enterSilentChip.isChecked = true
                SoundMode.VIBRATE -> enterVibrateChip.isChecked = true
                SoundMode.NORMAL -> enterNormalChip.isChecked = true
            }

            // Set exit mode chip
            when (h.exitSoundMode) {
                SoundMode.SILENT -> exitSilentChip.isChecked = true
                SoundMode.VIBRATE -> exitVibrateChip.isChecked = true
                SoundMode.NORMAL -> exitNormalChip.isChecked = true
            }
        } ?: run {
            dialogTitle.text = getString(R.string.add_hotspot)
        }
    }

    private fun setupButtons() {
        cancelButton.setOnClickListener {
            dismiss()
        }

        saveButton.setOnClickListener {
            saveHotspot()
        }
    }

    private fun saveHotspot() {
        val name = nameInput.text.toString().trim()
        if (name.isEmpty()) {
            nameInput.error = "Name is required"
            return
        }

        val radiusMeters = radiusInput.text.toString().toFloatOrNull() ?: 100f

        val enterMode = when {
            enterSilentChip.isChecked -> SoundMode.SILENT
            enterVibrateChip.isChecked -> SoundMode.VIBRATE
            else -> SoundMode.NORMAL
        }

        val exitMode = when {
            exitSilentChip.isChecked -> SoundMode.SILENT
            exitVibrateChip.isChecked -> SoundMode.VIBRATE
            else -> SoundMode.NORMAL
        }

        val newHotspot = Hotspot(
            id = hotspot?.id ?: 0,
            name = name,
            latitude = latitude,
            longitude = longitude,
            radiusMeters = radiusMeters,
            enterSoundMode = enterMode,
            exitSoundMode = exitMode,
            isEnabled = hotspot?.isEnabled ?: true
        )

        onSaveListener?.invoke(newHotspot)
        dismiss()
    }

    fun setOnSaveListener(listener: (Hotspot) -> Unit) {
        onSaveListener = listener
    }
}
