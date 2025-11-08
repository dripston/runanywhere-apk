package com.runanywhere.startup_hackathon20

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runanywhere.sdk.public.RunAnywhere
import com.runanywhere.sdk.public.extensions.listAvailableModels
import com.runanywhere.sdk.models.ModelInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.util.Log

// Simple Message Data Class
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

// ViewModel with in-memory chat history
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

    private val _transcribedText = MutableStateFlow<String>("")
    val transcribedText: StateFlow<String> = _transcribedText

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
        val isSoapRequest = text.contains("Create detailed medical summary for") ||
                text.contains("detailed medical summary for") ||
                text.contains("CLINICAL ASSESSMENT:") ||
                text.contains("SOAP note from:")

        var userMessageText = text

        if (isSoapRequest) {
            // Extract just the conversation part for display
            val conversationStart = text.indexOf("Create detailed medical summary for: ") + 37
            val conversationEnd = text.indexOf("\n\nFormat each section clearly:")
            if (conversationStart > 36 && conversationEnd > conversationStart) {
                val conversation = text.substring(conversationStart, conversationEnd).trim()
                userMessageText = "🩺 Patient Case:\n\n$conversation"
            } else if (text.contains("SOAP note from:")) {
                userMessageText = "🩺 Generating SOAP Note..."
            } else {
                userMessageText = "🩺 Medical Summary Request"
            }
        }

        // Add user message (show the conversation, not the full prompt)
        val newMessage = ChatMessage(
            text = userMessageText,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        _messages.value = _messages.value + listOf(newMessage)

        viewModelScope.launch {
            updateLoadingState(true)
            _statusMessage.value =
                if (isSoapRequest) "Generating SOAP note..." else "Generating response..."

            try {
                Log.d("ChatViewModel", "Starting generation with model: ${_currentModelId.value}")
                Log.d("ChatViewModel", "Full prompt: $text")

                // Generate response with streaming, using the full prompt (text)
                var assistantResponse = ""
                var tokenCount = 0

                val assistantMessage = ChatMessage(
                    text = "",
                    isUser = false,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + listOf(assistantMessage)

                RunAnywhere.generateStream(text).collect { token ->
                    tokenCount++
                    assistantResponse += token

                    // Log each token for debugging
                    Log.d("ChatViewModel", "Token $tokenCount: '$token'")
                    if (tokenCount % 10 == 0) {
                        Log.d(
                            "ChatViewModel",
                            "Response so far ($tokenCount tokens): '$assistantResponse'"
                        )
                    }

                    // Update assistant message in real-time
                    val newList = _messages.value.toMutableList()
                    val index = newList.indexOf(assistantMessage)
                    if (index != -1) {
                        newList[index] = ChatMessage(
                            text = assistantResponse,
                            isUser = false,
                            timestamp = System.currentTimeMillis()
                        )
                        _messages.value = newList
                    }
                }

                Log.d(
                    "ChatViewModel",
                    "Generation complete. Total tokens: $tokenCount, Final response: '$assistantResponse'"
                )
                _statusMessage.value =
                    if (isSoapRequest) "SOAP note generated successfully!" else "Response complete"

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error during generation: ${e.message}", e)
                val errorResponse = ChatMessage(
                    text = "Error: ${e.message}",
                    isUser = false,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + listOf(errorResponse)
                _statusMessage.value = "Error generating response"
            }

            updateLoadingState(false)
        }
    }

    fun sendMessageWithCallback(text: String, onComplete: (String) -> Unit) {
        if (_currentModelId.value == null) {
            _statusMessage.value = "Please load a model first"
            return
        }

        // Check if this is a SOAP note generation request
        val isSoapRequest = text.contains("SOAP note from:")

        var userMessageText = if (isSoapRequest) {
            "🩺 Generating SOAP Note..."
        } else {
            text
        }

        // Add user message
        val newMessage = ChatMessage(
            text = userMessageText,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        _messages.value = _messages.value + listOf(newMessage)

        viewModelScope.launch {
            updateLoadingState(true)
            _statusMessage.value = "Generating SOAP note..."

            try {
                Log.d("ChatViewModel", "Starting generation with callback for SOAP note")

                // Generate response with streaming
                var assistantResponse = ""
                var tokenCount = 0

                val assistantMessage = ChatMessage(
                    text = "",
                    isUser = false,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + listOf(assistantMessage)

                RunAnywhere.generateStream(text).collect { token ->
                    tokenCount++
                    assistantResponse += token

                    // Update assistant message in real-time
                    val newList = _messages.value.toMutableList()
                    val index = newList.indexOf(assistantMessage)
                    if (index != -1) {
                        newList[index] = ChatMessage(
                            text = assistantResponse,
                            isUser = false,
                            timestamp = System.currentTimeMillis()
                        )
                        _messages.value = newList
                    }
                }

                Log.d("ChatViewModel", "Generation complete, calling callback with SOAP note")

                // Call the callback with the final response
                onComplete(assistantResponse)

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error during generation: ${e.message}", e)
                val errorResponse = ChatMessage(
                    text = "Error: ${e.message}",
                    isUser = false,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + listOf(errorResponse)
                _statusMessage.value = "Error generating response"
            }

            updateLoadingState(false)
        }
    }

    fun refreshModels() {
        loadAvailableModels()
    }

    fun updateStatusMessage(message: String) {
        _statusMessage.value = message
    }

    fun updateTranscribedText(text: String) {
        _transcribedText.value = text
    }

    fun updateLoadingState(isLoading: Boolean) {
        _isLoading.value = isLoading
    }

    fun clearChatHistory() {
        _messages.value = emptyList()
    }

    fun generateSoapFromTranscription() {
        val text = _transcribedText.value
        if (text.isNotBlank()) {
            val soapPrompt = """
                Convert this conversation into a SOAP note format. Do NOT add any information that is not explicitly mentioned in the conversation. If a section has no information, write "Not mentioned" or "No information provided".
                
                Conversation: $text
                
                SOAP Note:
                
                SUBJECTIVE:
                
                OBJECTIVE:
                
                ASSESSMENT:
                
                PLAN:
            """.trimIndent()
            sendMessage(soapPrompt)
            _transcribedText.value = "" // Clear after generating
        }
    }
}
