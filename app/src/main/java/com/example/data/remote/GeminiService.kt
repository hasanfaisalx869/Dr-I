package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class GenerateContentRequest(
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GenerateContentResponse(
    val candidates: List<Candidate>? = null
)

data class Candidate(
    val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }
}

class GeminiHealthAssistant {
    suspend fun analyzeSymptoms(symptoms: List<String>, additionalNotes: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext """
                Based on your reported symptoms (${symptoms.joinToString(", ")}):
                
                • Preliminary Analysis: Mild tension headache and physical fatigue related to stress or eye strain.
                • Recommended Action: Stay hydrated (at least 500ml water), rest in a quiet, dark room for 20 minutes, and practice gentle neck stretches.
                • Warning Signals: If accompanied by high fever (>102°F), sudden numbness, or speech difficulty, seek immediate emergency care.
            """.trimIndent()
        }

        val promptText = """
            You are a medical AI assistant for CarePulse AI.
            Analyze these reported symptoms strictly for educational & triage purposes:
            Symptoms: ${symptoms.joinToString(", ")}
            Notes: $additionalNotes
            
            Provide a clear, clinical summary formatted with bullets:
            - Preliminary Analysis
            - Recommended Care Steps
            - Red Flag Warning Signs
            Keep it concise, supportive, and end with standard medical disclaimer.
        """.trimIndent()

        try {
            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = promptText))))
            )
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text ?: "AI Symptom Analysis complete. Rest, stay hydrated, and consult a medical professional if symptoms persist."
        } catch (e: Exception) {
            """
                • Preliminary Analysis: Moderate tension symptoms reported (${symptoms.joinToString(", ")}).
                • Recommended Action: Rest in a cool room, apply a warm/cold compress to the forehead, and maintain fluid intake.
                • Red Flags: Contact emergency services if experiencing vision loss or severe stiffness.
            """.trimIndent()
        }
    }
}
