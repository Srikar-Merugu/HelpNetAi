package com.niraj.helpnetai.ui.safety

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.niraj.helpnetai.BuildConfig
import com.niraj.helpnetai.data.model.ChatMessage
import com.niraj.helpnetai.databinding.FragmentSafetyTipsBinding
import kotlinx.coroutines.launch

class SafetyTipsFragment : Fragment() {

    private var _binding: FragmentSafetyTipsBinding? = null
    private val binding get() = _binding!!

    private lateinit var chatAdapter: ChatAdapter
    private val chatMessages = mutableListOf<ChatMessage>()

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 512
            },
            systemInstruction = content {
                text(
                    "You are HelpNet AI, a helpful emergency safety assistant. " +
                    "You specialize in first aid, emergency preparedness, safety tips, " +
                    "disaster response, and personal safety. Keep responses concise, " +
                    "practical, and easy to follow. Use numbered steps when giving " +
                    "instructions. If someone describes a life-threatening emergency, " +
                    "always advise calling emergency services first (112 in India)."
                )
            }
        )
    }

    private val chat by lazy {
        generativeModel.startChat()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSafetyTipsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupChat()
    }

    private fun setupChat() {
        chatAdapter = ChatAdapter()
        binding.rvChat.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = chatAdapter
        }

        // Welcome message
        addBotMessage("👋 Hi! I'm HelpNet AI. Ask me anything about first aid, emergency preparedness, or safety tips!")

        binding.btnSend.setOnClickListener { sendMessage() }

        binding.etChatInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else false
        }
    }

    private fun sendMessage() {
        val text = binding.etChatInput.text.toString().trim()
        if (text.isEmpty()) return

        binding.etChatInput.text.clear()
        addUserMessage(text)

        // Show loading
        binding.chatProgress.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = chat.sendMessage(text)
                val reply = response.text ?: "Sorry, I couldn't generate a response."
                addBotMessage(reply)
            } catch (e: Exception) {
                addBotMessage("⚠️ Error: ${e.localizedMessage ?: "Something went wrong. Please try again."}")
            } finally {
                binding.chatProgress.visibility = View.GONE
            }
        }
    }

    private fun addUserMessage(text: String) {
        chatMessages.add(ChatMessage(text = text, isUser = true))
        chatAdapter.submitList(chatMessages.toList())
        binding.rvChat.scrollToPosition(chatMessages.size - 1)
    }

    private fun addBotMessage(text: String) {
        chatMessages.add(ChatMessage(text = text, isUser = false))
        chatAdapter.submitList(chatMessages.toList())
        binding.rvChat.scrollToPosition(chatMessages.size - 1)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
