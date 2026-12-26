package com.meherai.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * A real check for the Gemini key: it asks the API which models the key can
 * use. A missing key, a wrong key and a good key all give different answers,
 * so the user sees the truth instead of a hopeful message.
 */
object GeminiKeyTest {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun check(rawKey: String): String = withContext(Dispatchers.IO) {
        val key = rawKey.trim()
        if (key.isBlank()) return@withContext "Pehle key daalein, phir test karein."
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models?key=$key")
            .get()
            .header("User-Agent", "okhttp/4.12.0")
            .build()
        try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.isSuccessful -> "Connection theek hai, Gemini chal raha hai."
                    response.code == 400 && body.contains("API_KEY_INVALID", true) ->
                        "Ye Gemini key galat lag rahi hai. AI Studio se nayi key banaiye."
                    response.code == 403 ->
                        "Gemini ne is key ko block kiya hai (403). Nayi key banaiye."
                    response.code == 429 -> "Gemini ki free limit khatam. Thodi der baad try karein."
                    else -> "Gemini test fail (${response.code}). ${body.take(120)}"
                }
            }
        } catch (e: Exception) {
            "Internet ya Gemini se connection nahi bana: ${e.message ?: "unknown"}"
        }
    }
}
