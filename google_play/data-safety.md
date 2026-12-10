# Google Play Data safety — source-based declaration guide

**Recommended declaration for the reviewed source:** the app does not collect or share any of the user data types covered by the Data safety form.

This is a source-based assessment of the current app implementation. Re-audit the exact release AAB, merged manifest, and all runtime dependencies before submitting the form. Google Play requires the form to reflect the distributed build and any SDK behavior, not just this document.

## Proposed Play Console answers

- Does the app collect or share any required user data types? **No.**
- Does the app share user data with third parties? **No.**
- Does the app use data for advertising, analytics, or developer-controlled profiling? **No.**
- Does the app create user accounts? **No.**
- Can users request deletion of an account or data held by the developer? **Not applicable: the app creates no account or developer-held profile; launch preferences stay on the device.**
- Ads declaration: **No, the app does not contain ads.**
- App access: **No login or reviewer credentials are required for the launcher itself.** The separate ChatGPT app may require its own sign-in; this app does not collect those credentials.

If Play Console presents a question about encryption in transit, do not claim that the app encrypts collected data: the launcher does not send data to a developer server. Follow the form's current branching logic for apps declaring no data collection.

## Evidence from the repository

- `app/src/main/AndroidManifest.xml`
  - No `<uses-permission>` declarations are present.
  - No microphone, camera, location, contacts, storage, Bluetooth, notification, or Internet permission is requested.
  - `android:allowBackup="false"` is set on the application.
  - The exported voice-interaction services are protected by the Android system permission `android.permission.BIND_VOICE_INTERACTION`.
- `ChatGptVoiceIntentFactory.java` builds an Activity intent from the saved settings. The default is `ACTION_VIEW` with `https://chatgpt.com/voice`, scoped to `com.openai.chatgpt`. External callers can trigger the saved settings and cannot supply their own extras, target, or URI grants.
- `LauncherPreferences.java` stores the launch target, including any URI the user supplies, and appearance and launch preferences locally. The system launcher query only lists apps with a launcher Activity.
- `ChatGptRecognitionService.java` immediately returns a recognition error. The voice assistant session launches the saved target without capturing audio.
- Runtime dependencies are Material Components, AndroidX DrawerLayout and their transitive UI dependencies. The launcher has no analytics, advertising, crash-reporting or networking SDK.

## Destination apps

Android passes the configured Intent data to the destination chosen by the user. The destination handles its own account, microphone access, processing and network activity under its own policy. For the default ChatGPT target, these activities are governed by OpenAI's policies.

The earlier Play Policy Insights scan covered the version with a fixed launch target. Review the exact signed bundle and its merged manifest before submitting the updated declaration.

## Re-audit before submission

1. Inspect the final merged manifest for the signed release build.
2. Inspect the release runtime dependency graph (not only `testImplementation`).
3. Confirm the release has no network calls, analytics, crash reporting or developer-managed storage.
4. Confirm the Play listing privacy policy and Data safety answers match the exact release artifact.
5. If any behavior changes, update both the policy and this declaration guide before submitting.
