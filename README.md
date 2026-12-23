# Meher AI — v0.3.0 Foundation Update

This update builds on the v0.2.0 local-first project. The existing Room database and `chat_messages` schema are preserved.

## Included
- Five bottom tabs: HOME, CHAT, HISTORY, FUNCTION, SETTING.
- Existing local chat remains connected to the same Room database.
- History tab displays saved messages and supports local text search.
- Settings sections: Your Profile, Your Assistant, Connections, Voice & Language, Chats & Memory, App Settings, About.
- Profile name and bio save locally.
- Assistant name, personality preset/custom instructions and preferred language save locally.
- Voice speed and preferred voice language save locally.
- Connections clearly reports that providers are not connected; API-key entry is intentionally not enabled until secure storage is implemented.

## Not yet connected
- Gemini/Gemini Live and Groq network calls.
- Secure API-key storage and connection tests.
- Full Function modules, voice calling, image understanding, smart memory, reminders, SOS and phone controls.
- Separate named chat threads and voice transcripts.

## Build on GitHub from Android
1. Extract this ZIP.
2. In your `Meher-ai-android` repository, replace the matching files with this project's files, preserving folders.
3. Commit and push to `main`.
4. Open GitHub Actions and wait for **Android debug APK** to finish.
5. Download artifact **meher-ai-v0.3.0-apk**.

## Data safety
- The Room database entity and database version are unchanged; existing local messages should remain compatible.
- Profile and preference values are stored locally using Android SharedPreferences in this foundation build.
- Do not enter API keys in this build: encrypted API-key storage is not implemented yet.
- No AI provider requests are made.
