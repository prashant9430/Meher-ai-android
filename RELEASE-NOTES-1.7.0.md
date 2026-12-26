# Meher AI 1.7.0 — Meher ka 3D chehra voice mode me

Voice mode me ab Meher khud dikhti hai: asli 3D character, jiski head hil ke breathing karti hai aur bolte waqt honth khulte hain.

## Naya
- **3D Meher (sirf voice mode)** — Chat tab > mic. glTF character, three.js/WebGL se render, chest-up framing, warm gold lighting. Chat me kuch nahi badla: chat saaf text hi hai (aapka rule).
- **Honth awaaz se chalte hain** — model ke `mouthOpen` morph target audio loudness se chalta hai, isliye bolte waqt honth hilte hain. `mouthSmile` rest par halka smile.
- **Head life** — sunte waqt neck halka tilt, sochte waqt head zyada tilt, idle me breathing.
- **3D: on/off chip** — agar phone par WebGL slow lage ya kuch garbar ho, ek tap me purana portrait wapas. Model load na ho to apne aap portrait par fallback (kaala box kabhi nahi).

## Saaf baat
- Base free rigged avatar hai (three.js ke sample ka Ready Player Me model), A2 jaisa chehra/lehenga nahi. Palette, lighting aur jewellery ka feel aage texture pass me aayega. Real-time photoreal skin is phone par possible nahi.
- Size: APK me ~2.5 MB juda (three.js + model). Filament wala rasta nahi liya kyunki uska latest version compileSdk 37 maangta hai, aur usse APK ~9 MB bhaari hota.

## Technical
- versionCode 19, versionName 1.7.0. Wahi signing key — 1.6.0 ke upar seedha install.
- Assets: `app/src/main/assets/web/` (meher.html, scene.js, three.min.js, GLTFLoader.js, meher.glb). Android WebView bridge: `MeherAndroid.ready()/failed()`; state push `MeherStage.set(state, level)`.
