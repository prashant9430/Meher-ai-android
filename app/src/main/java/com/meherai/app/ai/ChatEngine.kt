package com.meherai.app.ai

import com.meherai.app.data.ChatMessage
import com.meherai.app.data.ChatMessageDao
import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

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

    fun clearError() {
        error.value = null
    }

    suspend fun clearHistory() {
        dao.clearAll()
        error.value = null
        streaming.value = null
    }

    suspend fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || sending.value) return
        error.value = null
        dao.insert(ChatMessage(text = text, sender = "user"))

        val key = settings.groqKey
        if (key.isBlank()) {
            error.value = "Pehle Groq API key daalein: Settings > Connections."
            return
        }

        sending.value = true
        streaming.value = ""
        try {
            val history = dao.observeAll().first().takeLast(HISTORY_LIMIT)
            val messages = ArrayList<GroqClient.Message>(history.size + 1)
            messages.add(GroqClient.Message("system", settings.systemPrompt()))
            history.forEach { message ->
                messages.add(
                    GroqClient.Message(
                        if (message.sender == "user") "user" else "assistant",
                        message.text
                    )
                )
            }
            val builder = StringBuilder()
            when (val result = client.chatStream(key, settings.groqModel, messages) { piece ->
                builder.append(piece)
                streaming.value = builder.toString()
            }) {
                is GroqClient.Result.Ok -> {
                    dao.insert(ChatMessage(text = result.text, sender = "meher"))
                }
                is GroqClient.Result.Failure -> {
                    val partial = builder.toString().trim()
                    if (partial.isNotEmpty()) {
                        dao.insert(ChatMessage(text = partial, sender = "meher"))
                    }
                    error.value = result.message
                }
            }
        } finally {
            streaming.value = null
            sending.value = false
        }
    }

    /** Drops the last Meher reply and asks again for the same user message. */
    suspend fun regenerate() {
        if (sending.value) return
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
        try {
            val context = dao.observeAll().first().takeLast(HISTORY_LIMIT)
            val messages = ArrayList<GroqClient.Message>(context.size + 1)
            messages.add(GroqClient.Message("system", settings.systemPrompt()))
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
                is GroqClient.Result.Ok -> dao.insert(ChatMessage(text = result.text, sender = "meher"))
                is GroqClient.Result.Failure -> {
                    val partial = builder.toString().trim()
                    if (partial.isNotEmpty()) dao.insert(ChatMessage(text = partial, sender = "meher"))
                    error.value = result.message
                }
            }
        } finally {
            streaming.value = null
            sending.value = false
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
    }
}
