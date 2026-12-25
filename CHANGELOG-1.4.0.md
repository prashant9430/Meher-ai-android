# Meher AI 1.4.0 — motion aur design pass

Chat ab premium feel deta hai: jawab aate waqt dikhta hai ki Meher soch rahi hai, text gold cursor ke saath aata hai, aur beech me rok bhi sakte hain.

## Naya
- **Gold streaming caret** — jawab token-by-token aata hai, aage ek gold cursor shimmer karta hai; bubble par halka gold border.
- **Thinking card** — jawab shuru hone se pehle gold-tinted card: "Soch raha hoon…", live timer, aur teen steps jo samay ke saath chamakte hain (sawaal samajhna → points chunna → likhna). Pehla token aate hi card khud hat jata hai.
- **Stop button** — streaming ke beech send ki jagah stop; jo text aa chuka hai wo save ho jata hai.
- **Composer chips** — input ke upar "Sochna" toggle (on hone par model ko step-by-step sochne ka instruction jata hai) aur "Voice" chip jo seedha voice panel kholta hai.
- **Badlein** — kisi bhi jawab ke neeche apna pichhla message wapas composer me le aayein, edit karke bhejein.
- **Gold voice waveform** — voice active hone par 9 gold bars, Meher bol rahi ho to tez, sun rahi ho to dheere.

## Technical
- ChatEngine ab apna scope rakhta hai: `send(text, think)`, `regenerate(think)`, `stop()`. Stop partial reply ko NonCancellable insert se bachata hai; double-save se bachne ke liye stopRequested flag.
- versionCode 16, versionName 1.4.0. Wahi signing key — 1.3.0 ke upar seedha install.
