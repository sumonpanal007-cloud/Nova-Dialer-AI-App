package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateContent(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "AI Response unavailable: API key not set in Secrets."
        }

        try {
            val rootObj = JSONObject()
            
            // Contents array
            val contentsArr = JSONArray()
            val contentObj = JSONObject()
            val partsArr = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArr.put(partObj)
            contentObj.put("parts", partsArr)
            contentsArr.put(contentObj)
            rootObj.put("contents", contentsArr)

            // System Instruction if present
            if (systemInstruction != null) {
                val sysObj = JSONObject()
                val sysParts = JSONArray()
                val sysPart = JSONObject()
                sysPart.put("text", systemInstruction)
                sysParts.put(sysPart)
                sysObj.put("parts", sysParts)
                rootObj.put("systemInstruction", sysObj)
            }

            val requestUrl = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"
            val httpRequest = Request.Builder()
                .url(requestUrl)
                .post(rootObj.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(httpRequest).execute()
            val respString = response.body?.string() ?: ""

            if (response.isSuccessful && respString.isNotBlank()) {
                val jsonResp = JSONObject(respString)
                val candidates = jsonResp.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val candidateContent = firstCandidate.optJSONObject("content")
                    val candidateParts = candidateContent?.optJSONArray("parts")
                    if (candidateParts != null && candidateParts.length() > 0) {
                        val text = candidateParts.getJSONObject(0).optString("text", "")
                        return@withContext text.trim()
                    }
                }
                "No response from Gemini AI."
            } else {
                "AI generation unavailable (Status ${response.code})."
            }
        } catch (e: Exception) {
            "AI offline: ${e.localizedMessage ?: "Connection issue"}"
        }
    }
}
