# Meher AI 1.6.0 — voice jo baat karti hai, aur ek hi Meher

Is build me do cheezein badli hain: voice ab asli baatcheet jaisi hai, aur Meher ki personality ek jagah se aati hai — text aur voice dono me wahi insaan.

## Voice
- **Beech me boliye, wo ruk jaati hai** — aapke bolne ki awaaz aate hi uski awaaz band (barge-in), phir wo sunti hai. Server ki taraf se aane wala "interrupted" bhi handle hota hai.
- **Wo pehle hello bolti hai** — voice chat khulte hi ek chhoti warm line, khamoshi nahi.
- **Indian awaaz** — speech language code `hi-IN` (Hinglish/Hindi par) aur `en-IN`, isliye accent Indian lagta hai, flat US TTS nahi.
- **Waveform asli awaaz se chalta hai** — bars ab actual loudness se uchhalte hain, dikhawa nahi.
- **Transcript saaf** — Meher ki baat card me badi, aapki line neeche chhoti.

## Personality (ek jagah)
- Naya `ai/Persona.kt`: Meher kaun hai (young Indian woman, mid-20s), kaise bolti hai (chhoti lines, ek sawaal, no markdown, no "as an AI"), kya kabhi nahi kehti, aur "mujhe pakka nahi pata" kaise kehti hai.
- Text aur voice dono wahi prompt use karte hain, isliye dono me ek hi Meher milti hai.
- Tone: Balanced (calm, warm, precise), Friendly (playful, tease karti hai), Custom (aapka likha hua).

## Aapka UI/UX (v0.4.0 zip) merge ho gaya
- **Floating navigation bar** — translucent pill, gold active tab, spring scale. Aapka design.
- **Home hero with the orb** — gradient card, breathing orb core, "Talk to Meher" button. Aapka design, orb wahi jo aapne chuna tha.
- **Function Studio** — two-column tool gallery with tinted icon tiles, aapke design me, par ab asli kaam karne wale tools se bhara (to-do, reminder, calculator, planner, notes, mood, AI kahani/shayari/quiz, dashboard).
- Jo pehle se chal raha tha waisa hi hai: Groq chat, streaming, thinking card, stop, history, notes/tools, onboarding, voice. Chat saaf text hi hai.

## Technical
- versionCode 18, versionName 1.6.0. Wahi signing key — 1.5.0 ke upar seedha install.
- 3D character abhi is build me nahi hai; agla build uske liye hai.
