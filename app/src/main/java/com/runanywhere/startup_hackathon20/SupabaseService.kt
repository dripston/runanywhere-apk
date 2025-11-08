package com.runanywhere.startup_hackathon20

import android.util.Log
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SOAPNoteData(
    val patient_info: String,
    val soap_content: String,
    val generated_at: String,
    val keywords_used: String? = null,
    val session_type: String = "mobile_app"
)

object SupabaseService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    // TODO: Replace with BuildConfig after build
    private val supabaseUrl = "PLACEHOLDER_SUPABASE_URL"
    private val supabaseKey = "PLACEHOLDER_SUPABASE_KEY"

    fun saveSOAPNote(
        patientInfo: String,
        soapContent: String,
        keywordsUsed: String? = null,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("SupabaseService", " Saving SOAP note to Supabase...")
                
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                val soapNote = SOAPNoteData(
                    patient_info = patientInfo,
                    soap_content = soapContent,
                    generated_at = timestamp,
                    keywords_used = keywordsUsed,
                    session_type = "mobile_app"
                )

                val json = gson.toJson(soapNote)

                val request = Request.Builder()
                    .url("$supabaseUrl/rest/v1/soap_notes")
                    .addHeader("apikey", supabaseKey)
                    .addHeader("Authorization", "Bearer $supabaseKey")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .post(json.toRequestBody("application/json".toMediaType()))
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d("SupabaseService", " SOAP note saved successfully to Supabase")
                        onSuccess()
                    } else {
                        val errorBody = response.body?.string() ?: "Unknown error"
                        Log.e(
                            "SupabaseService",
                            " Failed to save SOAP note: ${response.code} - $errorBody"
                        )
                        onError("Save failed: ${response.code}")
                    }
                }
                
            } catch (e: Exception) {
                Log.e("SupabaseService", " Exception saving SOAP note: ${e.message}", e)
                onError(e.message ?: "Unknown error")
            }
        }
    }
}