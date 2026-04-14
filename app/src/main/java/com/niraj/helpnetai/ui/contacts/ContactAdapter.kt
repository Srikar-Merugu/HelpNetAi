package com.niraj.helpnetai.ui.contacts

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.model.EmergencyContact
import com.niraj.helpnetai.databinding.ItemContactBinding

class ContactAdapter(
    private val onCallClick: (EmergencyContact) -> Unit,
    private val onSmsClick: (EmergencyContact) -> Unit,
    private val onLongPress: (EmergencyContact) -> Unit
) : ListAdapter<EmergencyContact, ContactAdapter.ContactViewHolder>(ContactDiffCallback()) {

    // Color array for avatar backgrounds
    private val avatarColors = intArrayOf(
        0xFF1B2838.toInt(),
        0xFFE63946.toInt(),
        0xFF2EC4B6.toInt(),
        0xFF3B82F6.toInt(),
        0xFF8B5CF6.toInt(),
        0xFFFF6B35.toInt()
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class ContactViewHolder(
        private val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: EmergencyContact, position: Int) {
            binding.tvName.text = contact.name
            binding.tvPhone.text = contact.phone
            binding.tvRelationship.text = contact.relationship.ifEmpty { "Contact" }
            binding.tvInitial.text = contact.name.firstOrNull()?.uppercase() ?: "?"

            // Set avatar color based on position
            val colorIndex = position % avatarColors.size
            binding.avatarBg.background.setTint(avatarColors[colorIndex])

            // Set relationship color
            val relColor = when (contact.relationship.lowercase()) {
                "family" -> R.color.safety_green
                "friend" -> R.color.info_blue
                "doctor" -> R.color.cat_medical
                "neighbor" -> R.color.warning_orange
                else -> R.color.text_secondary
            }
            binding.tvRelationship.setTextColor(
                binding.root.context.getColor(relColor)
            )

            binding.btnCall.setOnClickListener { onCallClick(contact) }
            binding.btnSms.setOnClickListener { onSmsClick(contact) }
            binding.root.setOnLongClickListener {
                onLongPress(contact)
                true
            }
        }
    }

    class ContactDiffCallback : DiffUtil.ItemCallback<EmergencyContact>() {
        override fun areItemsTheSame(oldItem: EmergencyContact, newItem: EmergencyContact) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: EmergencyContact, newItem: EmergencyContact) =
            oldItem == newItem
    }
}
