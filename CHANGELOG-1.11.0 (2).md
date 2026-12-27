# Meher AI 1.11.0 (versionCode 23)

## Violet-gold theme (his approved mockup)
- Palette moved from maroon/velvet to the violet + gold grading of the approved mockup: deep purple space background (#0B0616 / #150A26), violet panels (#231038), gold accents (#F1CB7B), lavender secondary text (#B9A5D4).
- Home background now carries a violet bloom at the top instead of a flat gradient.
- Stat cards and quick tool tiles are gradient panels with a gold/violet hairline border, so nothing reads as default Material.
- Hero orb card: gold orbit ring around the orb, stronger violet glow behind it.

## Character and tagline
- Round character avatar with a gold-to-violet ring on Home, Chat and Settings (photo treatment taken from the second mockup).
- Tagline under the Home wordmark: "A Friend · A Guide · A Dream Companion".
- Voice screen gets the "SPEAK · LISTEN · FEEL" line under the title.

## 3D that keeps working
- If WebGL is missing, three.js fails to load, or the GLB cannot be read, the stage no longer goes dark: it draws an animated 2D orb (breathing core, two gold orbit rings, sparkles that react to the voice level) and says "3D: 2D mode (reason)" in small text instead of a red error.
- The real 3D path is unchanged and still loads from the bundled package through WebViewAssetLoader.

## Copy
- Chat and Function copy stays capability-first. The only line added is his own tagline from the mockup.
