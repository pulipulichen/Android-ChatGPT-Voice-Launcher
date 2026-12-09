# Google Play Data safety — source-based declaration guide

**Recommended declaration for the reviewed source:** the app does not collect or share any of the user data types covered by the Data safety form.

This is a source-based assessment of the current app implementation. Re-audit the exact release AAB, merged manifest, and all runtime dependencies before submitting the form. Google Play requires the form to reflect the distributed build and any SDK behavior, not just this document.

## Proposed Play Console answers

- Does the app collect or share any required user data types? **No.**
- Does the app share user data with third parties? **No.**
- Does the app use data for advertising, analytics, or developer-controlled profiling? **No.**
- Does the app create user accounts? **No.**
- Can users request deletion of an account or data held by the developer? **Not applicable: the app creates no account and stores no user data.**
- Ads declaration: **No, the app does not contain ads.**
- App access: **No login or reviewer credentials are required for the launcher itself.** The separate ChatGPT app may require its own sign-in; this app does not collect those credentials.

If Play Console presents a question about encryption in transit, do not claim that the app encrypts collected data: the app does not collect or transmit user data. Follow the form's current branching logic for apps declaring no data collection.

## Evidence from the repository

- `app/src/main/AndroidManifest.xml`
  - No `<uses-permission>` declarations are present.
  - No microphone, camera, location, contacts, storage, Bluetooth, notification, or Internet permission is requested.
  - `android:allowBackup="false"` is set on the application.
  - The exported voice-interaction services are protected by the Android system permission `android.permission.BIND_VOICE_INTERACTION`.
- `ChatGptVoiceIntentFactory.java`
  - Constructs an `ACTION_VIEW` intent with the constant URL `https://chatgpt.com/voice` and explicitly targets package `com.openai.chatgpt`.
  - It does not append account details, user input, transcripts, identifiers, or other user data to the URI.
- `ChatGptRecognitionService.java`
  - The compatibility recognition endpoint immediately returns `ERROR_RECOGNIZER_BUSY` and does not start audio capture.
- `ChatGptVoiceInteractionService.java`
  - Does not run hotword detection or start audio capture.
- `ChatGptVoiceInteractionSession.java`
  - Only launches the fixed intent created by `ChatGptVoiceIntentFactory`.
- `MainActivity.java`
  - Handles launch intents, opens the fixed ChatGPT Voice intent, opens Android default-assistant settings, and opens this public privacy policy.
  - No network client, user database, preference store, or file storage is implemented.
- `app/build.gradle`
  - The only declared dependency is JUnit under `testImplementation`; there are no runtime analytics, advertising, crash-reporting, or networking SDKs.

## Important distinction: the separate ChatGPT app

This app hands a fixed URL to the separately installed official ChatGPT app. The official app is responsible for its own account sign-in, microphone access, audio capture, speech processing, and conversations. Those activities are governed by OpenAI's own policies and are not data collection performed by this launcher. Do not describe this launcher as an offline ChatGPT client or claim that it controls the official app's data handling.

## Google Android Play Policy Insights result

The official [Android Play Policy Insights skill](https://github.com/android/skills/tree/main/play/play-policy-insights) was run against the source checkout on CT 21221. Its generated compliance report returned **Compliant** and found no confirmed policy risks. The only scanned data type was AUDIO, classified as local-only/no transmission. Manual inspection confirmed that the recognition-service endpoint immediately returns an error and the voice-interaction session only opens the fixed ChatGPT URL. This is an automated code review, not Google Play approval; rerun it against the final release source and inspect the final AAB before submission.

## Re-audit before submission

1. Inspect the final merged manifest for the signed release build.
2. Inspect the release runtime dependency graph (not only `testImplementation`).
3. Confirm no new network calls, analytics SDKs, crash reporters, logs, or persistent storage were added.
4. Confirm the Play listing privacy policy and Data safety answers match the exact release artifact.
5. If any behavior changes, update both the policy and this declaration guide before submitting.
