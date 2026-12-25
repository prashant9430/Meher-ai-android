package com.meherai.app.ai

import com.meherai.app.data.ChatMessage
import com.meherai.app.data.ChatMessageDao
import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Sends the conversation to Groq and stores Meher's reply in the local Room
 * database. History stays on the phone; only the messages themselves go to
 * the provider.
 */
class ChatEngine(
    private val dao: ChatMessageDao,
    private val settings: MeherSettings,
    private val client: GroqClient = GroqClient()
) {
    val sending = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    /** Live text of the reply as it arrives, null while nothing is streaming. */
    val streaming = MutableStateFlow<String?>(null)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    @Volatile private var stopRequested = false

    fun clearError() {
        error.value = null
    }

    suspend fun clearHistory() {
        dao.clearAll()
        error.value = null
        streaming.value = null
    }

    /** think = true asks for a careful, step-by-step answer. */
    fun send(raw: String, think: Boolean = false) {
        val text = raw.trim()
        if (text.isEmpty() || sending.value) return
        job = scope.launch {
            try {
                sendInternal(text, think)
            } catch (e: CancellationException) {
                // stop() already saved the partial reply
            } finally {
                streaming.value = null
                sending.value = false
            }
        }
    }

    /** Stops a reply that is still streaming and keeps what already arrived. */
    fun stop() {
        if (!sending.value) return
        stopRequested = true
        val partial = streaming.value?.trim().orEmpty()
        job?.cancel()
        streaming.value = null
        sending.value = false
        if (partial.isNotEmpty()) {
            scope.launch {
                withContext(NonCancellable) {
                    dao.insert(ChatMessage(text = partial, sender = "meher"))
                }
            }
        }
    }

    private suspend fun sendInternal(text: String, think: Boolean) {
        stopRequested = false
        error.value = null
        dao.insert(ChatMessage(text = text, sender = "user"))

        val key = settings.groqKey
        if (key.isBlank()) {
            error.value = "Pehle Groq API key daalein: Settings > Connections."
            return
        }

        sending.value = true
        streaming.value = ""
        val builder = StringBuilder()
        val prompt = if (think) settings.systemPrompt() + THINK_LINE else settings.systemPrompt()
        val history = dao.observeAll().first().takeLast(HISTORY_LIMIT)
        val messages = ArrayList<GroqClient.Message>(history.size + 1)
        messages.add(GroqClient.Message("system", prompt))
        history.forEach { message ->
            messages.add(
                GroqClient.Message(
                    if (message.sender == "user") "user" else "assistant",
                    message.text
                )
            )
        }
        when (val result = client.chatStream(key, settings.groqModel, messages) { piece ->
            builder.append(piece)
            streaming.value = builder.toString()
        }) {
            is GroqClient.Result.Ok -> {
                if (!stopRequested) dao.insert(ChatMessage(text = result.text, sender = "meher"))
            }
            is GroqClient.Result.Failure -> {
                val partial = builder.toString().trim()
                if (partial.isNotEmpty() && !stopRequested) {
                    dao.insert(ChatMessage(text = partial, sender = "meher"))
                }
                error.value = result.message
            }
        }
    }

    /** Drops the last Meher reply and asks again for the same user message. */
    fun regenerate(think: Boolean = false) {
        if (sending.value) return
        job = scope.launch {
            try {
                regenerateInternal(think)
            } catch (e: CancellationException) {
                // stopped by the user
            } finally {
                streaming.value = null
                sending.value = false
            }
        }
    }

    private suspend fun regenerateInternal(think: Boolean) {
        stopRequested = false
        val history = dao.observeAll().first()
        val lastReply = history.lastOrNull { it.sender != "user" } ?: return
        val lastUser = history.lastOrNull { it.sender == "user" } ?: return
        dao.deleteById(lastReply.id)
        error.value = null
        val key = settings.groqKey
        if (key.isBlank()) {
            error.value = "Pehle Groq API key daalein: Settings > Connections."
            return
        }
        sending.value = true
        streaming.value = ""
        val context = dao.observeAll().first().takeLast(HISTORY_LIMIT)
        val messages = ArrayList<GroqClient.Message>(context.size + 1)
        messages.add(
            GroqClient.Message(
                "system",
                if (think) settings.systemPrompt() + THINK_LINE else settings.systemPrompt()
            )
        )
        context.forEach { message ->
            messages.add(
                GroqClient.Message(
                    if (message.sender == "user") "user" else "assistant",
                    message.text
                )
            )
        }
        if (context.none { it.id == lastUser.id }) {
            messages.add(GroqClient.Message("user", lastUser.text))
        }
        val builder = StringBuilder()
        when (val result = client.chatStream(key, settings.groqModel, messages) { piece ->
            builder.append(piece)
            streaming.value = builder.toString()
        }) {
            is GroqClient.Result.Ok -> {
                if (!stopRequested) dao.insert(ChatMessage(text = result.text, sender = "meher"))
            }
            is GroqClient.Result.Failure -> {
                val partial = builder.toString().trim()
                if (partial.isNotEmpty() && !stopRequested) {
                    dao.insert(ChatMessage(text = partial, sender = "meher"))
                }
                error.value = result.message
            }
        }
    }

    suspend fun testConnection(key: String): String {
        val trimmed = key.trim()
        if (trimmed.isBlank()) return "Pehle key daalein, phir test karein."
        return when (val result = client.checkKey(trimmed)) {
            is GroqClient.Result.Ok -> "Connection theek hai. Groq ready hai."
            is GroqClient.Result.Failure -> result.message
        }
    }

    companion object {
        const val HISTORY_LIMIT = 20
        private const val THINK_LINE =
            "\nThink the problem through carefully before answering. Show only the final answer, but make it accurate."
    }
}
