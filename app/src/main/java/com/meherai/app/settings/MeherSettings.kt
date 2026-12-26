package com.meherai.app.settings

import android.content.Context
import android.content.SharedPreferences

/**
 * All of Meher's local preferences. Everything here lives on the phone only:
 * API keys are never written to the repository or sent anywhere except the
 * provider that needs them.
 */
class MeherSettings(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    init {
        // Keys must survive updates. SharedPreferences already does; this file
        // copy also restores them if the prefs are ever wiped.
        restoreKeysIfMissing()
    }

    private fun backupFile() = java.io.File(appContext.filesDir, "meher_keys.bak")

    private fun backupKeys() {
        try {
            backupFile().writeText(
                (prefs.getString(KEY_GROQ_KEY, "") ?: "") + "\n" +
                    (prefs.getString(KEY_GEMINI_KEY, "") ?: "")
            )
        } catch (e: Exception) {
            // a missing backup is not worth failing a save over
        }
    }

    private fun restoreKeysIfMissing() {
        try {
            val groqMissing = (prefs.getString(KEY_GROQ_KEY, "") ?: "").isBlank()
            val geminiMissing = (prefs.getString(KEY_GEMINI_KEY, "") ?: "").isBlank()
            if (!groqMissing && !geminiMissing) return
            val file = backupFile()
            if (!file.exists()) return
            val lines = file.readLines()
            val groq = lines.getOrNull(0)?.trim().orEmpty()
            val gemini = lines.getOrNull(1)?.trim().orEmpty()
            val editor = prefs.edit()
            if (groqMissing && groq.isNotBlank()) editor.putString(KEY_GROQ_KEY, groq)
            if (geminiMissing && gemini.isNotBlank()) editor.putString(KEY_GEMINI_KEY, gemini)
            editor.apply()
        } catch (e: Exception) {
            // nothing to restore
        }
    }

    // ---- AI connections -------------------------------------------------
    var groqKey: String
        get() = prefs.getString(KEY_GROQ_KEY, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_GROQ_KEY, value.trim()).apply()
            backupKeys()
        }

    var groqModel: String
        get() = prefs.getString(KEY_GROQ_MODEL, DEFAULT_GROQ_MODEL) ?: DEFAULT_GROQ_MODEL
        set(value) = prefs.edit().putString(KEY_GROQ_MODEL, value.ifBlank { DEFAULT_GROQ_MODEL }).apply()

    var geminiKey: String
        get() = prefs.getString(KEY_GEMINI_KEY, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_GEMINI_KEY, value.trim()).apply()
            backupKeys()
        }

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

    /** True once the first-run onboarding has been finished or skipped. */
    var onboarded: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDED, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDED, value).apply()

    fun hasGroqKey(): Boolean = groqKey.isNotBlank()

    /**
     * The instruction Meher follows for every reply. The person herself lives
     * in ai/Persona.kt so text and voice stay the same character.
     */
    fun systemPrompt(): String = com.meherai.app.ai.Persona.systemPrompt(
        assistantName = assistantName,
        mode = assistantMode,
        customTone = personality,
        language = assistantLanguage,
        userName = profileName,
        aboutUser = profileBio
    )

    /** Voice prompt: the same person plus the rules for a spoken conversation. */
    fun voicePrompt(): String = com.meherai.app.ai.Persona.voicePrompt(
        assistantName = assistantName,
        mode = assistantMode,
        customTone = personality,
        language = assistantLanguage,
        userName = profileName,
        aboutUser = profileBio
    )

    /** BCP-47 language for the speech engine, so she sounds Indian. */
    fun speechLanguageCode(): String? =
        com.meherai.app.ai.Persona.speechLanguageCode(assistantLanguage)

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
