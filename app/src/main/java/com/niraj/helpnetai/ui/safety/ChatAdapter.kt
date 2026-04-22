package com.niraj.helpnetai.ui.safety

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.model.ChatMessage
import android.widget.LinearLayout
import android.widget.TextView

class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(ChatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userBubble: LinearLayout = itemView.findViewById(R.id.userBubble)
        private val botBubble: LinearLayout = itemView.findViewById(R.id.botBubble)
        private val tvUserMessage: TextView = itemView.findViewById(R.id.tvUserMessage)
        private val tvBotMessage: TextView = itemView.findViewById(R.id.tvBotMessage)

        fun bind(message: ChatMessage) {
            if (message.isUser) {
                userBubble.visibility = View.VISIBLE
                botBubble.visibility = View.GONE
                tvUserMessage.text = message.text
            } else {
                userBubble.visibility = View.GONE
                botBubble.visibility = View.VISIBLE
                tvBotMessage.text = message.text
            }
        }
    }

    class ChatDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem.timestamp == newItem.timestamp && oldItem.isUser == newItem.isUser
        }

        override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
            return oldItem == newItem
        }
    }
}
