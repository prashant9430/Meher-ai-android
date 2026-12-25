# Meher AI 1.3.0

Function tab ke tools ab poore kaam karte hain, aur Settings me jo dikhta hai wo sach me chalta hai.

## Naya
- **Reminder** — time chunein (quick: 15 min / 1 ghanta / kal 8 baje ya date-time picker), reminder phone ke notification me aayega. Phone restart ke baad bhi reminder dobara set ho jata hai. Notification permission app khud maangta hai.
- **Calculator** — poora expression parser: brackets, precedence, power, decimal, percent, unary minus. Sab phone me, internet ke bina. Pichhle 12 hisaab list me.

## Theek kiya
- Function tab se Sketch Studio, Image Visualizer aur Creative Studio hata diye — wo kaam nahi karte the, aur jo dikhta hai wo chalna chahiye.
- Settings > Voice & Language: nakli "speaking speed" slider hata kar asli voice picker (Aoede, Kore, Puck, Charon, Leda, Orus, Zephyr) — chuni hui awaaz agli voice call me lagti hai. Voice language ab voice session ke prompt me jaati hai.
- Settings > App Settings ab asli cheezein dikhata hai: app version, notification status (settings kholne ka shortcut), AI provider status, assistant, aur "saara local data mitao" confirm ke saath.
- About me version aur feature list update; purani "ye build me nahi hai" wali lines hatayi.

## Technical
- Database v3 + migration 2->3 (`reminders` table). Chat, notes, tasks, moods safe.
- Reminder alarm: `AlarmManager.setWindow` (1 minute window) — koi exact-alarm permission nahi chahiye; `BOOT_COMPLETED` / `MY_PACKAGE_REPLACED` par re-arm.
- Naye permissions: POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED.
- versionCode 15, versionName 1.3.0. Wahi signing key — 1.2.0 ke upar seedha install.
