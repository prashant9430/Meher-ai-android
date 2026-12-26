package com.meherai.app.ai

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Base64
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Gemini Live voice session: mic audio goes up as 16 kHz PCM, Gemini answers
 * with 24 kHz PCM audio plus text transcripts of both sides.
 *
 * Free tier only, key comes from Settings.
 */
class VoiceSession {

    enum class State { IDLE, CONNECTING, LISTENING, SPEAKING, ERROR }

    val state = MutableStateFlow(State.IDLE)
    val userText = MutableStateFlow("")
    val modelText = MutableStateFlow("")
    val error = MutableStateFlow<String?>(null)

    /** 0f..1f loudness of whatever is happening right now: her voice or the user's. */
    val level = MutableStateFlow(0f)

    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .connectTimeout(20, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var scope: CoroutineScope? = null
    private var micJob: Job? = null
    private var record: AudioRecord? = null
    private var track: AudioTrack? = null
    private val pendingAudio = ArrayDeque<ByteArray>()

    fun isActive(): Boolean = state.value == State.CONNECTING ||
        state.value == State.LISTENING || state.value == State.SPEAKING

    fun connect(
        apiKey: String,
        systemPrompt: String,
        voiceName: String = VOICE,
        languageCode: String? = null
    ) {
        if (isActive()) return
        error.value = null
        userText.value = ""
        modelText.value = ""
        pendingAudio.clear()
        state.value = State.CONNECTING
        val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = sessionScope

        val url = "$ENDPOINT?key=$apiKey"
        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val setup = JSONObject().apply {
                    put("setup", JSONObject().apply {
                        put("model", MODEL)
                        put("generationConfig", JSONObject().apply {
                            put("responseModalities", org.json.JSONArray().put("AUDIO"))
                            put("speechConfig", JSONObject().apply {
                                if (!languageCode.isNullOrBlank()) put("languageCode", languageCode)
                                put("voiceConfig", JSONObject().apply {
                                    put("prebuiltVoiceConfig", JSONObject().apply {
                                        put("voiceName", voiceName.ifBlank { VOICE })
                                    })
                                })
                            })
                        })
                        put("outputAudioTranscription", JSONObject())
                        put("inputAudioTranscription", JSONObject())
                        put("systemInstruction", JSONObject().apply {
                            put("parts", org.json.JSONArray().put(JSONObject().apply {
                                put("text", systemPrompt)
                            }))
                        })
                    })
                }
                webSocket.send(setup.toString())
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text, sessionScope)
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val code = response?.code
                error.value = when {
                    code == 401 || code == 403 -> "Gemini key galat ya blocked lag rahi hai. Settings > Connections me Gemini key check karein."
                    code == 429 -> "Gemini free limit khatam ho gayi. Thodi der baad try karein."
                    t.message?.contains("timeout", true) == true -> "Gemini se connection nahi bana (timeout). Internet check karein."
                    else -> "Voice connection band ho gaya: ${t.message ?: "unknown"}"
                }
                stopInternal()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                stopInternal()
            }
        })
    }

    private fun handleMessage(text: String, sessionScope: CoroutineScope) {
        val root = try {
            JSONObject(text)
        } catch (e: Exception) {
            return
        }
        if (root.has("setupComplete")) {
            state.value = State.LISTENING
            startMic(sessionScope)
            greet()
            return
        }
        if (root.has("goAway")) {
            // Server is about to close (10 minute limit). End cleanly.
            error.value = "Session ka time poora hua. Dobara mic dabayein."
            stopInternal()
            return
        }
        val content = root.optJSONObject("serverContent") ?: return
        if (content.optBoolean("interrupted", false)) {
            stopPlayback()
            state.value = State.LISTENING
        }
        content.optJSONObject("inputTranscription")?.optString("text")?.let { piece ->
            if (piece.isNotEmpty()) userText.value = (userText.value + piece).takeLast(2000)
        }
        content.optJSONObject("outputTranscription")?.optString("text")?.let { piece ->
            if (piece.isNotEmpty()) modelText.value = (modelText.value + piece).takeLast(2000)
        }
        val parts = content.optJSONObject("modelTurn")?.optJSONArray("parts")
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val data = parts.optJSONObject(i)
                    ?.optJSONObject("inlineData")
                    ?.optString("data")
                if (!data.isNullOrEmpty()) {
                    val bytes = try {
                        Base64.decode(data, Base64.DEFAULT)
                    } catch (e: Exception) {
                        null
                    }
                    if (bytes != null) {
                        state.value = State.SPEAKING
                        queuePlayback(bytes)
                    }
                }
            }
        }
        if (content.optBoolean("turnComplete", false)) {
            state.value = if (pendingAudio.isEmpty()) State.LISTENING else State.SPEAKING
        }
    }

    /** Meher says hello first, so the room is not silent when the mic opens. */
    private fun greet() {
        try {
            val payload = JSONObject().apply {
                put("clientContent", JSONObject().apply {
                    put("turns", org.json.JSONArray().put(JSONObject().apply {
                        put("role", "user")
                        put("parts", org.json.JSONArray().put(JSONObject().apply {
                            put("text", "(voice chat just opened - greet me in one short warm line and ask what I need)")
                        }))
                    }))
                    put("turnComplete", true)
                })
            }
            webSocket?.send(payload.toString())
        } catch (e: Exception) {
            // a missing greeting is not an error worth showing
        }
    }

    /** Root-mean-square loudness of 16-bit PCM, normalised to 0..1. */
    private fun rmsOf(bytes: ByteArray, length: Int): Float {
        if (length < 2) return 0f
        var sum = 0.0
        var count = 0
        var i = 0
        while (i + 1 < length) {
            val sample = ((bytes[i + 1].toInt() shl 8) or (bytes[i].toInt() and 0xFF)).toShort()
            sum += sample.toDouble() * sample.toDouble()
            count++
            i += 2
        }
        if (count == 0) return 0f
        val rms = Math.sqrt(sum / count)
        return (rms / 6000.0).toFloat().coerceIn(0f, 1f)
    }

    @SuppressLint("MissingPermission")
    private fun startMic(sessionScope: CoroutineScope) {
        if (micJob != null) return
        micJob = sessionScope.launch {
            val minBuffer = AudioRecord.getMinBufferSize(
                MIC_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    MIC_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    minBuffer * 2
                )
            } catch (e: Exception) {
                error.value = "Mic start nahi ho paya: ${e.message ?: "unknown"}"
                state.value = State.ERROR
                return@launch
            }
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                error.value = "Mic start nahi ho paya (initialise fail)."
                state.value = State.ERROR
                recorder.release()
                return@launch
            }
            record = recorder
            recorder.startRecording()
            val buffer = ByteArray(CHUNK_BYTES)
            while (micJob?.isActive == true) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    val loud = rmsOf(buffer, read)
                    if (state.value == State.SPEAKING && loud > BARGE_IN_LEVEL) {
                        // Barge-in: the moment the user speaks, her voice stops.
                        stopPlayback()
                        state.value = State.LISTENING
                    }
                    level.value = (loud * 2.2f).coerceIn(0f, 1f)
                    val encoded = Base64.encodeToString(buffer.copyOf(read), Base64.NO_WRAP)
                    val payload = JSONObject().apply {
                        put("realtimeInput", JSONObject().apply {
                            put("audio", JSONObject().apply {
                                put("data", encoded)
                                put("mimeType", "audio/pcm;rate=$MIC_RATE")
                            })
                        })
                    }
                    webSocket?.send(payload.toString())
                }
            }
        }
    }

    private fun queuePlayback(bytes: ByteArray) {
        synchronized(pendingAudio) { pendingAudio.addLast(bytes) }
        if (track == null) initTrack()
        val audioTrack = track ?: return
        try {
            level.value = (rmsOf(bytes, bytes.size) * 2.2f).coerceIn(0f, 1f)
            audioTrack.write(bytes, 0, bytes.size)
            synchronized(pendingAudio) { pendingAudio.removeFirstOrNull() }
        } catch (e: Exception) {
            // ignore a broken write; the next chunk retries
        }
    }

    private fun initTrack() {
        try {
            val minBuffer = AudioTrack.getMinBufferSize(
                OUT_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val built = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(OUT_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer * 4)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            built.play()
            track = built
        } catch (e: Exception) {
            error.value = "Audio play nahi ho paya: ${e.message ?: "unknown"}"
        }
    }

    private fun stopPlayback() {
        try {
            track?.pause()
            track?.flush()
            track?.play()
        } catch (e: Exception) {
            // nothing to do
        }
        synchronized(pendingAudio) { pendingAudio.clear() }
    }

    fun stop() {
        try {
            webSocket?.send("{\"realtimeInput\":{\"audioStreamEnd\":true}}")
        } catch (e: Exception) {
            // ignore
        }
        stopInternal()
        webSocket?.close(1000, "done")
        webSocket = null
        // The OkHttp dispatcher stays alive so a second mic tap in the same
        // screen can open a fresh socket; shutting it down here would make
        // every later connect fail.
    }

    private fun stopInternal() {
        micJob?.cancel()
        micJob = null
        try {
            record?.stop()
        } catch (e: Exception) {
            // ignore
        }
        try {
            record?.release()
        } catch (e: Exception) {
            // ignore
        }
        record = null
        try {
            track?.stop()
            track?.release()
        } catch (e: Exception) {
            // ignore
        }
        track = null
        synchronized(pendingAudio) { pendingAudio.clear() }
        level.value = 0f
        scope?.cancel()
        scope = null
        if (state.value != State.ERROR) state.value = State.IDLE
    }

    companion object {
        private const val ENDPOINT =
            "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent"
        private const val MODEL = "models/gemini-live-1"
        private const val BARGE_IN_LEVEL = 0.18f
        const val VOICE = "Aoede"
        val VOICES = listOf(
            "Aoede" to "Aoede — soft, warm",
            "Kore" to "Kore — clear, steady",
            "Puck" to "Puck — upbeat",
            "Charon" to "Charon — deep",
            "Leda" to "Leda — young",
            "Orus" to "Orus — firm",
            "Zephyr" to "Zephyr — bright"
        )
        private const val MIC_RATE = 16000
        private const val OUT_RATE = 24000
        private const val CHUNK_BYTES = 3200 // 100 ms of 16 kHz 16-bit mono
    }
}
