package com.meherai.app.settings

import android.content.Context
import android.content.SharedPreferences

/**
 * All of Meher's local preferences. Everything here lives on the phone only:
 * API keys are never written to the repository or sent anywhere except the
 * provider that needs them.
 */
class MeherSettings(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    // ---- AI connections -------------------------------------------------
    var groqKey: String
        get() = prefs.getString(KEY_GROQ_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GROQ_KEY, value.trim()).apply()

    var groqModel: String
        get() = prefs.getString(KEY_GROQ_MODEL, DEFAULT_GROQ_MODEL) ?: DEFAULT_GROQ_MODEL
        set(value) = prefs.edit().putString(KEY_GROQ_MODEL, value.ifBlank { DEFAULT_GROQ_MODEL }).apply()

    var geminiKey: String
        get() = prefs.getString(KEY_GEMINI_KEY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_GEMINI_KEY, value.trim()).apply()

    // ---- Profile --------------------------------------------------------
    var profileName: String
        get() = prefs.getString(KEY_PROFILE_NAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PROFILE_NAME, value.trim()).apply()

    var profileBio: String
        get() = prefs.getString(KEY_PROFILE_BIO, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PROFILE_BIO, value.trim()).apply()

    // ---- Assistant ------------------------------------------------------
    var assistantName: String
        get() = prefs.getString(KEY_ASSISTANT_NAME, "Meher")?.ifBlank { "Meher" } ?: "Meher"
        set(value) = prefs.edit().putString(KEY_ASSISTANT_NAME, value.ifBlank { "Meher" }).apply()

    var assistantMode: String
        get() = prefs.getString(KEY_ASSISTANT_MODE, "Balanced") ?: "Balanced"
        set(value) = prefs.edit().putString(KEY_ASSISTANT_MODE, value).apply()

    var assistantLanguage: String
        get() = prefs.getString(KEY_ASSISTANT_LANGUAGE, "Auto Detect") ?: "Auto Detect"
        set(value) = prefs.edit().putString(KEY_ASSISTANT_LANGUAGE, value).apply()

    var personality: String
        get() = prefs.getString(KEY_PERSONALITY, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PERSONALITY, value.trim()).apply()

    // ---- Voice ----------------------------------------------------------
    var voiceSpeed: Float
        get() = prefs.getFloat(KEY_VOICE_SPEED, 1f)
        set(value) = prefs.edit().putFloat(KEY_VOICE_SPEED, value).apply()

    var voiceLanguage: String
        get() = prefs.getString(KEY_VOICE_LANGUAGE, "Auto Detect") ?: "Auto Detect"
        set(value) = prefs.edit().putString(KEY_VOICE_LANGUAGE, value).apply()

    /** Gemini Live prebuilt voice. Used when a voice session starts. */
    var voiceName: String
        get() = prefs.getString(KEY_VOICE_NAME, "Aoede")?.ifBlank { "Aoede" } ?: "Aoede"
        set(value) = prefs.edit().putString(KEY_VOICE_NAME, value.ifBlank { "Aoede" }).apply()

    /** Instruction used for spoken replies: system prompt plus voice language. */
    fun voicePrompt(): String {
        val base = systemPrompt()
        return when (voiceLanguage) {
            "Hindi" -> base + "\nSpeak in simple Hindi."
            "Hinglish" -> base + "\nSpeak in Hinglish (Hindi in Roman script mixed with English)."
            "English" -> base + "\nSpeak in simple English."
            "Urdu" -> base + "\nSpeak in simple Urdu."
            else -> base
        }
    }

    fun hasGroqKey(): Boolean = groqKey.isNotBlank()

    /** True once the first-run onboarding has been finished or skipped. */
    var onboarded: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    /**
     * The instruction Meher follows for every reply. Built from what the user
     * set in Settings so personality and language changes take effect at once.
     */
    fun systemPrompt(): String {
        val name = assistantName
        val sb = StringBuilder()
        sb.append("You are ").append(name)
            .append(", the AI assistant inside the Meher AI Android app. You are capable and direct.\n")
        when (assistantMode) {
            "Friendly", "Best Friend Mode" ->
                sb.append("Tone: friendly and casual, a little playful, simple everyday words. Stay useful, not chatty.\n")
            "Custom", "Custom Personality" ->
                if (personality.isNotBlank()) sb.append("Tone the user asked for: ").append(personality).append('\n')
            else ->
                sb.append("Tone: calm, precise and practical. Short answers, no filler, never preachy.\n")
        }
        when (assistantLanguage) {
            "Hindi" -> sb.append("Always reply in simple Hindi (Devanagari script).\n")
            "Hinglish" -> sb.append("Always reply in Hinglish (Hindi written in Roman script, mixed with common English words).\n")
            "English" -> sb.append("Always reply in simple English.\n")
            "Urdu" -> sb.append("Always reply in simple Urdu.\n")
            else -> sb.append("Reply in the same language the user writes in. If the user writes Hinglish, answer in Hinglish.\n")
        }
        val who = profileName
        if (who.isNotBlank()) sb.append("The user's name is ").append(who).append(". Address them by name sometimes.\n")
        if (profileBio.isNotBlank()) sb.append("What you know about the user: ").append(profileBio).append('\n')
        sb.append("Keep replies short and easy to read on a phone. Use plain text, no markdown tables or headings. ")
        sb.append("Never invent facts about the user's life, appointments or accounts. ")
        sb.append("If you are unsure, say so in one line instead of guessing.")
        return sb.toString()
    }

    companion object {
        const val FILE = "meher_settings"
        const val DEFAULT_GROQ_MODEL = "openai/gpt-oss-120b"

        private const val KEY_GROQ_KEY = "groq_api_key"
        private const val KEY_GROQ_MODEL = "groq_model"
        private const val KEY_GEMINI_KEY = "gemini_api_key"
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_PROFILE_BIO = "profile_bio"
        private const val KEY_ASSISTANT_NAME = "assistant_name"
        private const val KEY_ASSISTANT_MODE = "assistant_mode"
        private const val KEY_ASSISTANT_LANGUAGE = "assistant_language"
        private const val KEY_PERSONALITY = "custom_personality"
        private const val KEY_VOICE_SPEED = "voice_speed"
        private const val KEY_VOICE_LANGUAGE = "voice_language"
        private const val KEY_VOICE_NAME = "voice_name"
        private const val KEY_ONBOARDED = "onboarded"

        val GROQ_MODELS = listOf(
            "openai/gpt-oss-120b",
            "openai/gpt-oss-20b",
            "qwen/qwen3.8-27b"
        )
    }
}
