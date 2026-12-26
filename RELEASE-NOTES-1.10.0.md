# Meher AI 1.10.0 — asli naya type, aur woh bugs jo aapne pakde

## Typeface (sabse bada badlav)
- App apna font khud laata hai (Poppins: Regular, Medium, SemiBold, Bold) — ab phone ka system font app ko cursive nahi bana sakta.
- Ek hi type scale poore app me: display, title, body, caption. Body text bada aur bright hai, headings bold, labels medium — plum background par padhne me saaf.
- Tab labels 10sp SemiBold.

## Aapke screenshots se mile bugs
- **3D "Failed to fetch"**: WebView file:// se model fetch nahi kar sakta. Ab assets https://appassets.androidplatform.net/ se serve hote hain (WebViewAssetLoader), isliye GLB local hi rehta hai aur fetch chalta hai. Koi network se download nahi hota.
- **Keys update ke baad gayab**: keys SharedPreferences me rehti hain, aur ab ek backup copy app ke private files me bhi likhi jaati hai; agar prefs khali mile to startup par wahi se restore ho jaati hain.
- **Tab bar labels nav bar ke neeche kat rahe the**: navigation bar inset padding lagaya.

## Technical
- versionCode 22, versionName 1.10.0. Wahi signing key — 1.9.0 ke upar seedha install.
- Naya: MeherTheme.kt (font family + type scale), res/font/poppins_*.ttf, dependency androidx.webkit:webkit:1.12.1.
