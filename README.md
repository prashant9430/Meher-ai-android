# Meher AI — Android AI companion

Meher AI ek personal Android app hai: apni AI companion jo bolti hai, likhti hai, aur aapke kaam yaad rakhti hai. Kotlin + Jetpack Compose, poora local-first — chat, notes, tasks sab phone me save hote hain.

## Features

- **AI chat (Groq)** — free Groq API key se asli jawab, live streaming ke saath, pichhli 20 messages ka context.
- **Voice (Gemini Live)** — mic dabayein aur bol ke baat karein; aapki baat aur uska jawab transcript me, jo history me save hota hai.
- **Personality & language** — Meher Mode / Best Friend Mode / Custom, aur Hindi / Hinglish / English / Urdu.
- **Function tab tools** — To-do, Daily Planner, Notes & Journal, Mood Journal (sab local), aur AI se kahani, shayari aur quiz. Personal Dashboard bhi.
- **History** — searchable local chat history (Room).
- Dark-gold Meher look, cosmic splash artwork.

## Install (phone par)

1. Releases page se latest `MeherAI-<version>.apk` download karein.
2. Phone me "unknown sources" se install allow karein (Android ek warning dikhata hai, ye normal hai).
3. App kholein → **Settings → Connections** → apni free keys daalein:
   - **Groq key** (text chat): [console.groq.com](https://console.groq.com) → API Keys.
   - **Gemini key** (voice): [aistudio.google.com](https://aistudio.google.com).
4. "Test connection" dabayein. Bas.

Keys sirf phone me (SharedPreferences) save hoti hain — repo me kabhi nahi jaati.

## Build

GitHub Actions har push par signed release APK banata hai (`.github/workflows/release-apk.yml`) aur us version ke release me attach karta hai.

Local build:

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleRelease
```

## Signing

`app/meher-release.jks` repo me hai (password build.gradle.kts me) taaki har build ka signature same rahe aur naya APK purane ke upar seedha install ho. Ye ek personal app ki key hai, kisi store ya account se judi nahi. Agar kabhi Play Store par daalna ho to naya upload key banega.

## Structure

```
app/src/main/java/com/meherai/app/
  MainActivity.kt        — screens: Home, Chat, History, Function, Settings
  FunctionTools.kt       — Function tab ke tools
  ai/GroqClient.kt       — Groq chat (streaming + error mapping)
  ai/ChatEngine.kt       — chat state + Room me save
  ai/VoiceSession.kt     — Gemini Live voice session
  ai/WriterEngine.kt     — kahani / shayari / quiz
  data/                  — Room entities, DAOs, database + migrations
  settings/MeherSettings.kt — preferences + system prompt
```
