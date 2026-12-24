package com.meherai.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/**
 * Tiny client for Groq's OpenAI-compatible chat endpoint.
 *
 * Free tier only. The key comes from the user's own Settings screen and is
 * never stored in the repository.
 */
class GroqClient {

    data class Message(val role: String, val content: String)

    sealed class Result {
        data class Ok(val text: String) : Result()
        data class Failure(val message: String) : Result()
    }

    suspend fun chat(
        apiKey: String,
        model: String,
        messages: List<Message>,
        maxTokens: Int = 900
    ): Result = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("model", model)
            put("temperature", 0.7)
            put("max_tokens", maxTokens)
            put("stream", false)
            put("messages", JSONArray().apply {
                messages.forEach { m ->
                    put(JSONObject().apply {
                        put("role", m.role)
                        put("content", m.content)
                    })
                }
            })
        }
        try {
            val conn = open(apiKey, CHAT_URL, "POST")
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val text = readAll(conn, code in 200..299)
            conn.disconnect()
            if (code !in 200..299) return@withContext Result.Failure(describe(code, text))
            val reply = parseReply(text)
            if (reply.isBlank()) Result.Failure("Meher ka jawab khali aaya. Dobara try karein.")
            else Result.Ok(reply)
        } catch (e: SocketTimeoutException) {
            Result.Failure("Groq se jawab nahi aaya (timeout). Internet check karke dobara try karein.")
        } catch (e: Exception) {
            Result.Failure("Network problem: ${e.message ?: "unknown"}. Internet check karein.")
        }
    }

    /**
     * Same request with stream=true: every token arrives as a server-sent event
     * and is passed to [onDelta] so the bubble can fill in live.
     */
    suspend fun chatStream(
        apiKey: String,
        model: String,
        messages: List<Message>,
        maxTokens: Int = 900,
        onDelta: (String) -> Unit
    ): Result = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("model", model)
            put("temperature", 0.7)
            put("max_tokens", maxTokens)
            put("stream", true)
            put("messages", JSONArray().apply {
                messages.forEach { m ->
                    put(JSONObject().apply {
                        put("role", m.role)
                        put("content", m.content)
                    })
                }
            })
        }
        try {
            val conn = open(apiKey, CHAT_URL, "POST")
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val body = readAll(conn, false)
                conn.disconnect()
                return@withContext Result.Failure(describe(code, body))
            }
            val builder = StringBuilder()
            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (line.startsWith("data:")) {
                        val data = line.removePrefix("data:").trim()
                        if (data.isNotEmpty() && data != "[DONE]") {
                            val piece = parseDelta(data)
                            if (piece.isNotEmpty()) {
                                builder.append(piece)
                                onDelta(piece)
                            }
                        }
                    }
                    line = reader.readLine()
                }
            }
            conn.disconnect()
            val text = builder.toString().trim()
            if (text.isEmpty()) Result.Failure("Meher ka jawab khali aaya. Dobara try karein.")
            else Result.Ok(text)
        } catch (e: SocketTimeoutException) {
            Result.Failure("Groq se jawab nahi aaya (timeout). Internet check karke dobara try karein.")
        } catch (e: Exception) {
            Result.Failure("Network problem: ${e.message ?: "unknown"}. Internet check karein.")
        }
    }

    private fun parseDelta(raw: String): String = try {
        val choices = JSONObject(raw).optJSONArray("choices")
        val delta = choices?.optJSONObject(0)?.optJSONObject("delta")
        delta?.optString("content") ?: ""
    } catch (e: Exception) {
        ""
    }

    /** Cheap key check used by the "Test connection" button. */
    suspend fun checkKey(apiKey: String): Result = withContext(Dispatchers.IO) {
        try {
            val conn = open(apiKey, MODELS_URL, "GET")
            val code = conn.responseCode
            val text = readAll(conn, code in 200..299)
            conn.disconnect()
            if (code in 200..299) Result.Ok("ok") else Result.Failure(describe(code, text))
        } catch (e: SocketTimeoutException) {
            Result.Failure("Groq se jawab nahi aaya (timeout). Internet check karke dobara try karein.")
        } catch (e: Exception) {
            Result.Failure("Network problem: ${e.message ?: "unknown"}. Internet check karein.")
        }
    }

    private fun open(apiKey: String, url: String, method: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.requestMethod = method
        conn.connectTimeout = 15000
        conn.readTimeout = 60000
        conn.setRequestProperty("Authorization", "Bearer $apiKey")
        conn.setRequestProperty("Content-Type", "application/json")
        conn.setRequestProperty("Accept", "application/json")
        conn.setRequestProperty("User-Agent", USER_AGENT)
        conn.doInput = true
        if (method == "POST") conn.doOutput = true
        return conn
    }

    private fun readAll(conn: HttpURLConnection, ok: Boolean): String {
        val stream = if (ok) conn.inputStream else conn.errorStream
        if (stream == null) return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            val sb = StringBuilder()
            var line = reader.readLine()
            while (line != null) {
                sb.append(line)
                line = reader.readLine()
            }
            sb.toString()
        }
    }

    private fun parseReply(raw: String): String = try {
        val choices = JSONObject(raw).optJSONArray("choices")
        val first = choices?.optJSONObject(0)
        first?.optJSONObject("message")?.optString("content") ?: ""
    } catch (e: Exception) {
        ""
    }

    private fun describe(code: Int, raw: String): String {
        val serverMessage = try {
            JSONObject(raw).optJSONObject("error")?.optString("message") ?: ""
        } catch (e: Exception) {
            ""
        }
        return when (code) {
            400 -> if (serverMessage.isNotBlank())
                "Groq ne request reject ki: $serverMessage"
            else "Groq ne request reject ki. Model ka naam check karein."
            401 -> "Groq API key galat lag rahi hai. Settings > Connections me key dobara check karein."
            403 -> "Groq ne is key ko allow nahi kiya. Key dobara banayein."
            404 -> "Model nahi mila. Settings > Connections me doosra model chunein."
            429 -> "Free limit khatam ho gayi. Thodi der baad try karein ya doosra model chunein."
            in 500..599 -> "Groq server par problem hai. Thodi der baad try karein."
            else -> if (serverMessage.isNotBlank()) "Groq error ($code): $serverMessage"
            else "Groq error ($code). Dobara try karein."
        }
    }

    companion object {
        private const val USER_AGENT = "MeherAI-Android/1.0"
        private const val BASE = "https://api.groq.com/openai/v1"
        private const val CHAT_URL = "$BASE/chat/completions"
        private const val MODELS_URL = "$BASE/models"
    }
}
