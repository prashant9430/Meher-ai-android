# Meher AI 1.8.0 — Voice alag, Chat alag, dono keys ka setup ek jaisa

## Naya
- **Voice ka apna tab** — bottom bar me mic. Chat ab sirf text hai: na mic, na 3D, na voice panel. Voice screen par 3D Meher, mic, listening state aur transcript.
- **Screen kabhi khali nahi** — voice screen par Meher ka portrait hamesha dikhta hai. 3D uske upar sirf tab aata hai jab wo sach me frame render kar chuka ho. Fail hone par chhoti "3D error" line (tap karke copy) aur portrait rehta hai.
- **3D ab khud batata hai kya galat hai** — WebGL check, model load error, JS error, aur 7 second ka frame watchdog. Sab reason app me dikhta hai, taaki aap bhej sakein.
- **Dono keys ka ek jaisa setup** — Settings > Connections me do cards: Groq (chat ka dimaag) aur Gemini (awaaz ka dimaag). Dono me: kaam kya hai, key kahan se lena hai (button + URL), 2 steps, Paste, masked field, Save, aur asli Test. Har card par apna connected / not connected dot. Gemini test asli API call karta hai.
- Chat aur voice ek hi Meher hain: same history, same personality. Voice ki baat chat history me text ban ke aati hai.

## Technical
- versionCode 20, versionName 1.8.0. Wahi signing key — 1.7.0 ke upar seedha install.
- Naye files: `ConnectionsScreen.kt` (dono key cards), `ai/GeminiKeyTest.kt`, `MeherStage.kt` (portrait + WebView 3D + error surface).
