# Koda

Koda is a BYOK (Bring Your Own Key) Android AI chat / agent app — Muse-style
chat experience with your own API keys, stored encrypted only on your device.

- **Providers (BYOK):** Anthropic, OpenAI, Gemini, OpenRouter, DeepSeek, Custom (OpenAI-compatible)
- **Chat:** streaming responses, Markdown + code blocks, multiple chats, history (Room)
- **Agent loop:** Plan → Execute → Verify → Fix, with Effort levels (Low / Medium / High / Default)
- **Extras:** Projects, Artifacts, Skills
- **Design:** Muse-style, light clean theme, brand blue `#0C64DF`

## Build

```sh
./gradlew assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`.

CI builds the APK on every push to `main` via GitHub Actions
(`.github/workflows/build-apk.yml`) — binary assets (launcher icons,
Gradle wrapper jar) are stored as `binaries.tar.gz.b64` and restored in CI.

## Privacy

API keys are stored encrypted on-device (Android Keystore /
EncryptedSharedPreferences), never logged, and never sent to any Koda server —
there is no backend.
