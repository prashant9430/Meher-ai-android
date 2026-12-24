package com.meherai.app.ai

import com.meherai.app.settings.MeherSettings
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Short one-shot writing jobs for the Function tab: stories, shayari and
 * quizzes. Same free Groq key as the chat.
 */
class WriterEngine(
    private val settings: MeherSettings,
    private val client: GroqClient = GroqClient()
) {
    val busy = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)

    fun clearError() {
        error.value = null
    }

    suspend fun write(kind: String, prompt: String): String? {
        val key = settings.groqKey
        if (key.isBlank()) {
            error.value = "Pehle Groq API key daalein: Settings > Connections."
            return null
        }
        val clean = prompt.trim()
        if (clean.isEmpty()) {
            error.value = "Pehle topic ya idea likhein."
            return null
        }
        error.value = null
        busy.value = true
        return try {
            val system = when (kind) {
                "story" ->
                    "You are a warm storyteller for an Indian reader. Write an original short story in simple Hinglish " +
                        "unless the user asks for another language. Keep it under 400 words, with a clear beginning, " +
                        "middle and end. No headings, no markdown, plain paragraphs only."
                "poem" ->
                    "You are a shayari and poetry writer. Write an original piece on the user's topic in simple Hinglish " +
                        "unless they ask for another language. Keep it under 20 lines. Plain text only, no headings."
                "quiz" ->
                    "You write friendly general-knowledge quizzes. Give exactly 5 questions with 4 options each, " +
                        "then an answer key at the end. Simple Hinglish unless asked otherwise. Plain text only."
                else ->
                    "You are a helpful writing assistant. Answer in simple Hinglish unless the user asks otherwise. " +
                        "Plain text only."
            }
            val messages = listOf(
                GroqClient.Message("system", system),
                GroqClient.Message("user", clean)
            )
            when (val result = client.chat(key, settings.groqModel, messages, maxTokens = 1200)) {
                is GroqClient.Result.Ok -> result.text
                is GroqClient.Result.Failure -> {
                    error.value = result.message
                    null
                }
            }
        } finally {
            busy.value = false
        }
    }
}
