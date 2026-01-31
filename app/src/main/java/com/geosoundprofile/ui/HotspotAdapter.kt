package com.geosoundprofile.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.geosoundprofile.R
import com.geosoundprofile.data.Hotspot
import com.geosoundprofile.data.SoundMode
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch

class HotspotAdapter(
    private val onItemClick: (Hotspot) -> Unit,
    private val onDeleteClick: (Hotspot) -> Unit,
    private val onEnabledChanged: (Hotspot, Boolean) -> Unit
) : ListAdapter<Hotspot, HotspotAdapter.HotspotViewHolder>(HotspotDiffCallback()) {

    private var lastAnimatedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HotspotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hotspot, parent, false)
        return HotspotViewHolder(view)
    }

    override fun onBindViewHolder(holder: HotspotViewHolder, position: Int) {
        val hotspot = getItem(position)
        holder.bind(hotspot)
        
        // Animate items as they appear
        if (position > lastAnimatedPosition) {
            val animation = AnimationUtils.loadAnimation(holder.itemView.context, android.R.anim.fade_in)
            animation.duration = 300
            holder.itemView.startAnimation(animation)
            lastAnimatedPosition = position
        }
    }

    override fun onViewDetachedFromWindow(holder: HotspotViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.itemView.clearAnimation()
    }

    fun resetAnimationState() {
        lastAnimatedPosition = -1
    }

    inner class HotspotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView as MaterialCardView
        private val nameText: TextView = itemView.findViewById(R.id.textHotspotName)
        private val detailsText: TextView = itemView.findViewById(R.id.textHotspotDetails)
        private val enterChip: TextView = itemView.findViewById(R.id.chipEnterMode)
        private val exitChip: TextView = itemView.findViewById(R.id.chipExitMode)
        private val enabledSwitch: MaterialSwitch = itemView.findViewById(R.id.switchEnabled)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.buttonDelete)

        fun bind(hotspot: Hotspot) {
            nameText.text = hotspot.name
            detailsText.text = "${hotspot.radiusMeters.toInt()}m radius"
            
            // Set sound mode chips
            enterChip.text = getSoundModeEmoji(hotspot.enterSoundMode) + " " + getSoundModeText(hotspot.enterSoundMode)
            exitChip.text = getSoundModeEmoji(hotspot.exitSoundMode) + " " + getSoundModeText(hotspot.exitSoundMode)
            
            // Set switch state without triggering listener
            enabledSwitch.setOnCheckedChangeListener(null)
            enabledSwitch.isChecked = hotspot.isEnabled
            
            // Update card appearance based on enabled state
            updateCardAppearance(hotspot.isEnabled)
            
            enabledSwitch.setOnCheckedChangeListener { _, isChecked ->
                updateCardAppearance(isChecked)
                onEnabledChanged(hotspot, isChecked)
            }

            cardView.setOnClickListener {
                onItemClick(hotspot)
            }

            deleteButton.setOnClickListener {
                // Add a scale animation on click
                it.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction {
                        it.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                        onDeleteClick(hotspot)
                    }
                    .start()
            }
        }

        private fun updateCardAppearance(isEnabled: Boolean) {
            cardView.alpha = if (isEnabled) 1.0f else 0.6f
            cardView.strokeWidth = if (isEnabled) 2 else 0
        }

        private fun getSoundModeText(mode: SoundMode): String {
            return when (mode) {
                SoundMode.SILENT -> "Silent"
                SoundMode.VIBRATE -> "Vibrate"
                SoundMode.NORMAL -> "Normal"
            }
        }

        private fun getSoundModeEmoji(mode: SoundMode): String {
            return when (mode) {
                SoundMode.SILENT -> "🔇"
                SoundMode.VIBRATE -> "📳"
                SoundMode.NORMAL -> "🔔"
            }
        }
    }

    class HotspotDiffCallback : DiffUtil.ItemCallback<Hotspot>() {
        override fun areItemsTheSame(oldItem: Hotspot, newItem: Hotspot): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Hotspot, newItem: Hotspot): Boolean {
            return oldItem == newItem
        }
    }
}
