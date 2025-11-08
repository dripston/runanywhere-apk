package com.runanywhere.startup_hackathon20

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runanywhere.sdk.public.RunAnywhere
import com.runanywhere.sdk.public.extensions.listAvailableModels
import com.runanywhere.sdk.models.ModelInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Simple Message Data Class
data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

// ViewModel
class ChatViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _availableModels = MutableStateFlow<List<ModelInfo>>(emptyList())
    val availableModels: StateFlow<List<ModelInfo>> = _availableModels

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress

    private val _currentModelId = MutableStateFlow<String?>(null)
    val currentModelId: StateFlow<String?> = _currentModelId

    private val _statusMessage = MutableStateFlow<String>("Initializing...")
    val statusMessage: StateFlow<String> = _statusMessage

    init {
        loadAvailableModels()
    }

    private fun loadAvailableModels() {
        viewModelScope.launch {
            try {
                val models = listAvailableModels()
                _availableModels.value = models
                _statusMessage.value = "Ready - Please download and load a model"
            } catch (e: Exception) {
                _statusMessage.value = "Error loading models: ${e.message}"
            }
        }
    }

    fun downloadModel(modelId: String) {
        viewModelScope.launch {
            try {
                _statusMessage.value = "Downloading model..."
                RunAnywhere.downloadModel(modelId).collect { progress ->
                    _downloadProgress.value = progress
                    _statusMessage.value = "Downloading: ${(progress * 100).toInt()}%"
                }
                _downloadProgress.value = null
                _statusMessage.value = "Download complete! Please load the model."
            } catch (e: Exception) {
                _statusMessage.value = "Download failed: ${e.message}"
                _downloadProgress.value = null
            }
        }
    }

    fun loadModel(modelId: String) {
        viewModelScope.launch {
            try {
                _statusMessage.value = "Loading model..."
                val success = RunAnywhere.loadModel(modelId)
                if (success) {
                    _currentModelId.value = modelId
                    _statusMessage.value = "Model loaded! Ready to chat."
                } else {
                    _statusMessage.value = "Failed to load model"
                }
            } catch (e: Exception) {
                _statusMessage.value = "Error loading model: ${e.message}"
            }
        }
    }

    fun sendMessage(text: String) {
        if (_currentModelId.value == null) {
            _statusMessage.value = "Please load a model first"
            return
        }

        // Check if this is a SOAP note generation request
        val isSoapRequest = text.contains("You are a medical professional assistant") ||
                text.contains("generate a SOAP note") ||
                text.contains("Doctor-Patient Conversation:")

        var userMessageText = text

        if (isSoapRequest) {
            // Extract just the conversation part for display
            val conversationMarker = "Doctor-Patient Conversation:\n"
            val conversationIndex = text.indexOf(conversationMarker)
            if (conversationIndex != -1) {
                userMessageText = "🎙️ Medical Conversation Recorded:\n" +
                        text.substring(conversationIndex + conversationMarker.length)
            }
        }

        // Add user message (show the conversation, not the full prompt)
        _messages.value += ChatMessage(userMessageText, isUser = true)

        viewModelScope.launch {
            _isLoading.value = true
            _statusMessage.value =
                if (isSoapRequest) "Generating SOAP note..." else "Generating response..."

            try {
                // Generate response with streaming, using the full prompt (text)
                var assistantResponse = ""
                RunAnywhere.generateStream(text).collect { token ->
                    assistantResponse += token

                    // Update assistant message in real-time
                    val currentMessages = _messages.value.toMutableList()
                    if (currentMessages.lastOrNull()?.isUser == false) {
                        currentMessages[currentMessages.lastIndex] =
                            ChatMessage(assistantResponse, isUser = false)
                    } else {
                        // Add prefix for SOAP notes
                        val responsePrefix = if (isSoapRequest) "📋 Generated SOAP Note:\n\n" else ""
                        currentMessages.add(
                            ChatMessage(
                                responsePrefix + assistantResponse,
                                isUser = false
                            )
                        )
                    }
                    _messages.value = currentMessages
                }

                _statusMessage.value =
                    if (isSoapRequest) "SOAP note generated successfully!" else "Response complete"

            } catch (e: Exception) {
                _messages.value += ChatMessage("Error: ${e.message}", isUser = false)
                _statusMessage.value = "Error generating response"
            }

            _isLoading.value = false
        }
    }

    fun refreshModels() {
        loadAvailableModels()
    }

    fun updateStatusMessage(message: String) {
        _statusMessage.value = message
    }
}
