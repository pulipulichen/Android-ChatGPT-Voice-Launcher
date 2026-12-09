# Play Policy Insights — automated compliance report

- Scan date reported by the Android skill: 2026-12-09
- Repository: `pulipulichen/Android-ChatGPT-Voice-Launcher`
- Package: `tw.ericstar.chatgptvoicelauncher`
- Source revision audited: `bb315f707b12e988bee67607e89ba43b6cbe7ca9`
- Result: **Compliant**

## Findings

- No confirmed policy risks were identified.
- The only detected data type was **AUDIO (voice or sound recordings)**, classified as local-only access with no evidence of network transmission or exfiltration.
- The app was not yet published, so the scanner had no existing Play Console Data safety declaration to compare.
- Manual source review confirmed:
  - `ChatGptRecognitionService` immediately returns `ERROR_RECOGNIZER_BUSY`; it does not start audio capture.
  - `ChatGptVoiceInteractionService` does not run hotword detection.
  - `ChatGptVoiceInteractionSession` only launches the fixed URL intent.
  - `ChatGptVoiceIntentFactory` passes only `https://chatgpt.com/voice` to the separately installed `com.openai.chatgpt` package; it does not attach audio, transcripts, credentials, or user identifiers.
  - The manifest has no `uses-permission` declarations. The voice-interaction services use the system-protected `BIND_VOICE_INTERACTION` binding permission.
  - Runtime dependencies do not include analytics, advertising, crash-reporting, or networking SDKs.

## Build verification on CT 21221

- `clean testDebugUnitTest assembleDebug lintDebug`: passed.
- Lint: **0 errors, 2 warnings**.
  - `OldTargetApi`: target API 36 is below the newest locally installed platform API 37. API 36 is nevertheless the current Google Play submission minimum for new apps and updates as of December 2026.
  - `AndroidGradlePluginVersion`: Gradle 8.13 is older than the latest version detected by lint (8.14.8); this is advisory, not a build failure.
- The unsigned `bundleRelease` task produced an AAB. A production-signed AAB has not yet been verified because the production keystore workflow in issue #1 remains open.

## Interpretation and limitations

This is an AI-assisted static/source audit, not a Google Play approval or legal certification. The final signed AAB, merged manifest, runtime dependency graph, Play Console declarations, and listing assets must be checked again before submission. Re-run Play Policy Insights after any change that introduces microphone capture, audio processing, network access, third-party SDKs, or persistent storage.

References:
- [Google Android Play Policy Insights skill](https://github.com/android/skills/tree/main/play/play-policy-insights)
- [Google Play target API requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
