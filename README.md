# Meher AI — Android Starter (Milestone 0)

This is the initial native Android project foundation for phone-first development.

## Included
- Kotlin + Jetpack Compose
- Dark premium starter UI
- Bottom navigation shell: Home, Chat, Create, Planner, Settings
- Placeholder module screens
- GitHub Actions workflow to build a debug APK in the cloud
- No provider API keys and no live AI integration yet

## Build from an Android phone using GitHub
1. Create a new GitHub repository named `meher-ai-android`.
2. Upload the contents of this ZIP to the repository root (not the ZIP itself).
3. Open the repository's **Actions** tab.
4. Select **Android debug APK** and tap **Run workflow** (or push to `main`).
5. Wait for the workflow to finish.
6. Open the completed workflow run and download the `meher-ai-debug-apk` artifact.
7. Extract the artifact ZIP and install `app-debug.apk` on your phone. Allow installation from that source if Android asks.

## Important
- This is a starter source project, not a prebuilt APK.
- AI providers, Supabase, Room database and permissions are intentionally not wired yet.
- Do not paste API keys into source files or GitHub commits.
- `minSdk 26` is a provisional baseline; validate the actual supported-device list before release.
- If the Gradle/Android plugin versions become incompatible, update them together and rerun the workflow.

## Downloads

Both source ZIPs are in [`_source/`](_source/) so they can be downloaded directly from GitHub on a phone:

- `_source/Meher_AI_Android_Starter.zip` - this starter project
- `_source/Meher_AI_Complete_Blueprint.zip` - the full Meher AI blueprint
