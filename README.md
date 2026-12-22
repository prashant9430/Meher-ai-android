# Meher AI — Milestone 1

This update adds a local-first chat foundation.

## New in 0.2.0
- Internet permission declared for upcoming secure AI requests (no network calls are made yet).
- Room database stores chat messages locally on the device.
- Chat screen supports sending and viewing saved local messages.
- Start chat quick action opens the Chat tab.
- API keys are not included; no AI provider is connected yet.

## Apply to your GitHub repository
1. Download and extract this ZIP.
2. Open your `Meher-ai-android` repository.
3. Replace the matching project files with the files from this folder. Keep the folder structure.
4. Commit the changes to `main`.
5. Open Actions and check the `Android debug APK` workflow.
6. Download the artifact named `meher-ai-milestone-1-apk` after a green build.

## Important
- This milestone is a local chat prototype, not an AI chatbot yet.
- Messages are stored in the app's local Room database.
- No Supabase connection or Gemini/Groq API key is present.
- Internet permission alone does not send data anywhere.
- Do not put API keys in Kotlin source, app config, or the APK.
