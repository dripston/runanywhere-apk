package com.runanywhere.startup_hackathon20

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.media.MediaRecorder
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.runanywhere.startup_hackathon20.ui.theme.Startup_hackathon20Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import com.google.gson.JsonParser
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Startup_hackathon20Theme {
                ChatScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel = viewModel()) {
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val availableModels by viewModel.availableModels.collectAsState()
    val downloadProgress by viewModel.downloadProgress.collectAsState()
    val currentModelId by viewModel.currentModelId.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var showModelSelector by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Custom Audio Recorder
    val audioRecorder = remember {
        AudioRecorder(context, { transcription -> 
            val soapPrompt = """
                Convert this conversation into a SOAP note format. Do NOT add any information that is not explicitly mentioned in the conversation. If a section has no information, write "Not mentioned" or "No information provided".
                
                Conversation: $transcription
                
                SOAP Note:
                
                SUBJECTIVE:
                
                OBJECTIVE:
                
                ASSESSMENT:
                
                PLAN:
            """.trimIndent()
            viewModel.sendMessage(soapPrompt)
        }, { status -> 
            viewModel.updateStatusMessage(status)
        })
    }

    // Test API connection when component is first created
    LaunchedEffect(Unit) {
        // Skip API test - go directly to ready state
        viewModel.updateStatusMessage("✅ Ready to record - Tap microphone to start")
    }

    // Permission Handling
    val recordAudioPermissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Medical SOAP Note Generator") },
                actions = {
                    TextButton(onClick = { showModelSelector = !showModelSelector }) {
                        Text("Models")
                    }
                }
            )
        },
        floatingActionButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Start Recording Button
                FloatingActionButton(
                    onClick = {
                        if (recordAudioPermissionState.status.isGranted && !isRecording) {
                            audioRecorder.startRecording()
                            isRecording = true
                        } else if (!recordAudioPermissionState.status.isGranted) {
                            recordAudioPermissionState.launchPermissionRequest()
                        }
                    },
                    containerColor = if (isRecording)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Start Recording")
                }

                // Stop Recording Button
                if (isRecording) {
                    FloatingActionButton(
                        onClick = {
                            audioRecorder.stopRecording()
                            isRecording = false
                        },
                        containerColor = MaterialTheme.colorScheme.secondary
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop Recording")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Status bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = when {
                    isRecording -> MaterialTheme.colorScheme.errorContainer
                    statusMessage.contains("Processing") -> MaterialTheme.colorScheme.tertiaryContainer
                    statusMessage.contains("✅") -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                },
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (isRecording) {
                        Text(
                            text = "🔴 Recording medical conversation... Tap stop when finished",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        // Show progress for API processing
                        if (statusMessage.contains("Processing") || statusMessage.contains("📤")) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    downloadProgress?.let { progress ->
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                    }
                }
            }

            // Model selector (collapsible)
            if (showModelSelector) {
                ModelSelector(
                    models = availableModels,
                    currentModelId = currentModelId,
                    onDownload = { modelId -> viewModel.downloadModel(modelId) },
                    onLoad = { modelId -> viewModel.loadModel(modelId) },
                    onRefresh = { viewModel.refreshModels() }
                )
            }

            // Messages List
            val listState = rememberLazyListState()

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
            }

            // Auto-scroll to bottom when new messages arrive
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            // Text Input Field
            TextField(
                value = messageText,
                onValueChange = { messageText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                label = { Text("Enter doctor-patient conversation or use microphone for longer recordings") },
                minLines = 3
            )

            // Send Button
            Button(
                onClick = {
                    val soapPrompt = """
                        Convert this conversation into a SOAP note format. Do NOT add any information that is not explicitly mentioned in the conversation. If a section has no information, write "Not mentioned" or "No information provided".
                        
                        Conversation: $messageText
                        
                        SOAP Note:
                        
                        SUBJECTIVE:
                        
                        OBJECTIVE:
                        
                        ASSESSMENT:
                        
                        PLAN:
                    """.trimIndent()
                    viewModel.sendMessage(soapPrompt)
                    messageText = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Generate SOAP Note")
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (message.isUser)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = if (message.isUser) "You" else "AI",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun ModelSelector(
    models: List<com.runanywhere.sdk.models.ModelInfo>,
    currentModelId: String?,
    onDownload: (String) -> Unit,
    onLoad: (String) -> Unit,
    onRefresh: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Available Models",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onRefresh) {
                    Text("Refresh")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (models.isEmpty()) {
                Text(
                    text = "No models available. Initializing...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(models) { model ->
                        ModelItem(
                            model = model,
                            isLoaded = model.id == currentModelId,
                            onDownload = { onDownload(model.id) },
                            onLoad = { onLoad(model.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModelItem(
    model: com.runanywhere.sdk.models.ModelInfo,
    isLoaded: Boolean,
    onDownload: () -> Unit,
    onLoad: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isLoaded)
                MaterialTheme.colorScheme.tertiaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = model.name,
                style = MaterialTheme.typography.titleSmall
            )

            if (isLoaded) {
                Text(
                    text = "✓ Currently Loaded",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.weight(1f),
                        enabled = !model.isDownloaded
                    ) {
                        Text(if (model.isDownloaded) "Downloaded" else "Download")
                    }

                    Button(
                        onClick = onLoad,
                        modifier = Modifier.weight(1f),
                        enabled = model.isDownloaded
                    ) {
                        Text("Load")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    Startup_hackathon20Theme {
        ChatScreen()
    }
}

class AudioRecorder(
    private val context: android.content.Context,
    private val onTranscription: (String) -> Unit,
    private val onStatusUpdate: (String) -> Unit
) {
    private var mediaRecorder: MediaRecorder? = null
    private var isRecording = false
    private var recordingJob: kotlinx.coroutines.Job? = null
    private var chunkCounter = 0
    private var fullTranscription = StringBuilder()
    private var currentAudioFile: File? = null

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val apiKey = "sk_yvvgwbo7_M37IrctP50aUDvu5YAs4ZP2V"

    fun testApiConnection() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("AudioRecorder", "Testing Sarvam API connection...")
                onStatusUpdate("🔍 Testing Sarvam API connection...")

                // Create a simple request to test the API endpoint
                val request = Request.Builder()
                    .url("https://api.sarvam.ai/speech-to-text-translate")
                    .addHeader("api-subscription-key", apiKey)
                    .get() // Using GET to test connection without sending actual data
                    .build()

                client.newCall(request).execute().use { response ->
                    when (response.code) {
                        200, 400, 422 -> {
                            // 200 = OK, 400/422 = Expected for GET request (we need POST with audio)
                            Log.d("AudioRecorder", "✅ Sarvam API connection successful")
                            onStatusUpdate("✅ Sarvam API connected - Ready to record")
                        }

                        401, 403 -> {
                            Log.e(
                                "AudioRecorder",
                                "❌ Sarvam API authentication failed: ${response.code}"
                            )
                            onStatusUpdate("❌ Sarvam API authentication failed - Check API key")
                        }

                        else -> {
                            Log.w("AudioRecorder", "⚠️ Sarvam API returned: ${response.code}")
                            onStatusUpdate("⚠️ Sarvam API connection issue - Code: ${response.code}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AudioRecorder", "❌ Sarvam API connection test failed: ${e.message}")
                onStatusUpdate("❌ Network error - Check internet connection")
            }
        }
    }

    fun startRecording() {
        if (isRecording) return

        Log.d("AudioRecorder", "Starting recording...")
        isRecording = true
        chunkCounter = 0
        fullTranscription.clear()
        onStatusUpdate("🔴 Recording medical conversation...")
        
        recordingJob = CoroutineScope(Dispatchers.IO).launch {
            Log.d("AudioRecorder", "Recording job started")
            try {
                while (isRecording) {
                    recordAndProcessChunk()
                    if (isRecording) {
                        Log.d("AudioRecorder", "Waiting 29 seconds for next chunk...")
                        delay(29000) // Wait 29 seconds before next chunk
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                Log.d("AudioRecorder", "Recording job cancelled - user stopped recording")
            } finally {
                Log.d("AudioRecorder", "Recording job ended")
                // Final cleanup will be handled by stopRecording()
            }
        }
    }

    fun stopRecording() {
        Log.d("AudioRecorder", "Stopping recording...")
        isRecording = false

        // Don't cancel the job immediately - let it finish processing current chunk
        // recordingJob?.cancel()

        // Stop current recording and process the chunk immediately
        mediaRecorder?.apply {
            try {
                stop()
                release()
                Log.d("AudioRecorder", "MediaRecorder stopped and released")
            } catch (e: Exception) {
                Log.e("AudioRecorder", "Error stopping MediaRecorder: ${e.message}")
            }
        }
        mediaRecorder = null
        
        // Process the current chunk if it exists
        currentAudioFile?.let { audioFile ->
            if (audioFile.exists() && audioFile.length() > 0) {
                Log.d("AudioRecorder", "Processing final chunk on stop...")
                onStatusUpdate("📤 Processing final recording...")
                CoroutineScope(Dispatchers.IO).launch {
                    sendToSarvamAPI(audioFile)

                    // Clean up file after processing
                    if (audioFile.exists()) {
                        val deleted = audioFile.delete()
                        Log.d("AudioRecorder", "Final audio file deleted: $deleted")
                    }

                    // Send final transcription after processing
                    if (fullTranscription.isNotEmpty()) {
                        Log.d("AudioRecorder", "Sending final transcription: ${fullTranscription.length} characters")
                        onTranscription(fullTranscription.toString())
                        onStatusUpdate("✅ Recording processed and SOAP note generated!")
                    } else {
                        Log.w("AudioRecorder", "No transcription available")
                        onStatusUpdate("❌ No audio was transcribed")
                    }
                }
            } else {
                onStatusUpdate("❌ No audio recorded")
            }
        } ?: run {
            onStatusUpdate("❌ No recording found")
        }

        currentAudioFile = null
    }

    private suspend fun recordAndProcessChunk() {
        val audioFile = File(context.cacheDir, "audio_chunk_${chunkCounter++}.mp4")
        currentAudioFile = audioFile
        Log.d("AudioRecorder", "Starting chunk ${chunkCounter} recording to: ${audioFile.absolutePath}")
        
        try {
            // Start recording chunk
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile.absolutePath)
                prepare()
                start()
                Log.d("AudioRecorder", "MediaRecorder started for chunk ${chunkCounter}")
            }

            onStatusUpdate("🎙️ Recording chunk ${chunkCounter} (${chunkCounter * 29}s)...")

            // Record for 29 seconds or until stopped
            var secondsRecorded = 0
            while (isRecording && secondsRecorded < 29) {
                delay(1000) // Check every second
                secondsRecorded++
            }

            Log.d("AudioRecorder", "Chunk ${chunkCounter} recorded for ${secondsRecorded} seconds")

            // Stop recording chunk if mediaRecorder is still active
            mediaRecorder?.apply {
                try {
                    stop()
                    release()
                    Log.d("AudioRecorder", "MediaRecorder stopped for chunk ${chunkCounter}")
                } catch (e: Exception) {
                    Log.e("AudioRecorder", "Error stopping MediaRecorder in chunk: ${e.message}")
                }
            }
            mediaRecorder = null

            // Check file size
            Log.d("AudioRecorder", "Audio file size: ${audioFile.length()} bytes")

            // Send to Sarvam API only if we're still in a valid state
            if (audioFile.exists() && audioFile.length() > 1000) { // Minimum reasonable file size
                onStatusUpdate("📤 Processing chunk ${chunkCounter}...")
                sendToSarvamAPI(audioFile)

                // Clean up file after processing
                if (audioFile.exists()) {
                    val deleted = audioFile.delete()
                    Log.d("AudioRecorder", "Audio file deleted: $deleted")
                }
            } else {
                Log.w(
                    "AudioRecorder",
                    "Audio file is too small or doesn't exist: ${audioFile.length()} bytes"
                )
                onStatusUpdate("❌ Audio chunk ${chunkCounter} too small")
            }

            currentAudioFile = null

        } catch (e: kotlinx.coroutines.CancellationException) {
            Log.d(
                "AudioRecorder",
                "Recording chunk ${chunkCounter} was cancelled - this is expected when user stops"
            )
            // Don't treat cancellation as an error - it's expected when user stops
            currentAudioFile = null
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Error recording chunk ${chunkCounter}: ${e.message}", e)
            onStatusUpdate("Error recording chunk: ${e.message}")
            currentAudioFile = null
        }
    }

    private suspend fun sendToSarvamAPI(audioFile: File) {
        Log.d(
            "AudioRecorder",
            "Sending to Sarvam API: ${audioFile.name} (${audioFile.length()} bytes)"
        )

        try {
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file", 
                    audioFile.name,
                    audioFile.asRequestBody("audio/mp4".toMediaType())
                )
                .addFormDataPart("model", "saaras:v2.5")
                .build()

            val request = Request.Builder()
                .url("https://api.sarvam.ai/speech-to-text-translate")
                .addHeader("api-subscription-key", apiKey)
                .post(requestBody)
                .build()

            Log.d("AudioRecorder", "Making API request to Sarvam...")

            client.newCall(request).execute().use { response ->
                Log.d("AudioRecorder", "API Response: ${response.code} - ${response.message}")

                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    Log.d("AudioRecorder", "Response body: $responseBody")

                    // Parse JSON response and extract transcript using Gson
                    responseBody?.let { json ->
                        try {
                            val root = JsonParser.parseString(json).asJsonObject
                            val transcript = root.get("transcript")?.asString
                            if (transcript != null && transcript.isNotBlank()) {
                                Log.d("AudioRecorder", "Transcript received: $transcript")
                                fullTranscription.append(transcript).append(" ")
                                onStatusUpdate(
                                    "✅ Processed chunk ${chunkCounter}: ${
                                        transcript.take(
                                            50
                                        )
                                    }..."
                                )
                            } else {
                                Log.w("AudioRecorder", "Transcript is null or empty in response")
                                onStatusUpdate("❌ Empty transcript for chunk ${chunkCounter}")
                            }
                        } catch (e: Exception) {
                            Log.e("AudioRecorder", "JSON Parse Error: ${e.message}", e)
                            onStatusUpdate("❌ JSON Parse Error: ${e.message}")
                        }
                    }
                } else {
                    Log.e("AudioRecorder", "API Error: ${response.code} - ${response.message}")
                    val errorBody = response.body?.string()
                    Log.e("AudioRecorder", "Error body: $errorBody")
                    onStatusUpdate("❌ API Error: ${response.code}")
                }
            }
        } catch (e: IOException) {
            Log.e("AudioRecorder", "Network Error: ${e.message}", e)
            onStatusUpdate("❌ Network Error: ${e.message}")
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Unexpected Error: ${e.message}", e)
            onStatusUpdate("❌ Error: ${e.message}")
        }
    }
}
