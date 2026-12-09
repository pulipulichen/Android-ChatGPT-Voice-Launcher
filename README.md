# Android-ChatGPT-Voice-Launcher

A small Android intent bridge that forwards supported assistant and voice-command intents to the official ChatGPT app in Voice Mode.

The forwarding target is the exact Android intent verified on-device:

- Action: ACTION_VIEW
- URL: https://chatgpt.com/voice
- Package: com.openai.chatgpt

## Features

- Handles Android ASSIST and VOICE_COMMAND intents.
- Exposes a stable custom action for automation apps.
- Exposes the chatgptvoice://open deep link.
- Registers a VoiceInteractionService so Android can offer this app as a selectable digital assistant.
- Starts the official ChatGPT app directly, rather than opening a browser.
- Does not request microphone, accessibility, notification-listener, or network permissions.
- Does not implement always-on listening or wake-word detection.

The official ChatGPT app remains responsible for microphone access, audio capture, sign-in, and the voice conversation itself. The declared recognition-service endpoint is a no-op compatibility component; it immediately returns an error and never opens the microphone.

## Build

Requirements:

- JDK 17 or newer
- Android SDK Platform 36
- Android SDK Build-Tools 36.0.0

Build the debug APK:

    ./gradlew assembleDebug

Run JVM tests and Android lint:

    ./gradlew testDebugUnitTest lintDebug

APK output:

    app/build/outputs/apk/debug/app-debug.apk

Install on a connected device:

    adb install -r app/build/outputs/apk/debug/app-debug.apk

### Build a signed release locally

The release build uses these environment variables:

- `SIGNING_KEYSTORE_FILE`: path to the JKS keystore
- `SIGNING_STORE_PASSWORD`: keystore password
- `SIGNING_KEY_PASSWORD`: private-key password
- `SIGNING_KEY_ALIAS`: key alias

Then run:

    ./gradlew assembleRelease

Without these variables, the release variant is left unsigned. The debug build always uses Android's normal debug signing and does not depend on the release keystore.

## Launch intents

Use the custom action from an automation app:

    adb shell am start -a tw.ericstar.chatgptvoicelauncher.OPEN_VOICE -p tw.ericstar.chatgptvoicelauncher

Use the standard Android voice-command action:

    adb shell am start -a android.intent.action.VOICE_COMMAND -p tw.ericstar.chatgptvoicelauncher

Use the deep link:

    adb shell am start -a android.intent.action.VIEW -d chatgptvoice://open -p tw.ericstar.chatgptvoicelauncher

The app also accepts android.intent.action.ASSIST.

## Set as the default digital assistant

1. Install and open ChatGPT Voice Launcher once.
2. Tap "設定為預設數位助理".
3. In Android Settings, open Default apps, then Digital assistant app.
4. Select ChatGPT Voice Launcher.
5. Invoke the system assistant gesture or hardware shortcut.

The exact Settings labels vary by Android vendor.

## Scope and limitations

This app is a launcher/intent bridge, not a replacement ChatGPT client. It relies on the official ChatGPT app continuing to handle the https://chatgpt.com/voice URL. It does not bypass ChatGPT sign-in or subscription requirements.

Selecting this app as the system digital assistant does not create an always-listening wake word. Hotword detection is intentionally out of scope. A separate trigger (system gesture, hardware button, or automation app) must send one of the supported intents.

No microphone permission is declared because this app never records audio. Audio capture and microphone permission prompts are handled by the official ChatGPT app.

## Google Play publication materials

The Google Play listing draft, Data safety evidence, Play Policy Insights result, store graphics, and GitHub Release template are maintained in [`google_play/`](google_play/README.md). The proposed store listing title is `Voice Mode Launcher`; the in-app label still needs to be aligned before production.

## Continuous integration and releases

GitHub Actions runs unit tests, assembles the debug APK, and runs Android lint on pushes to main, pull requests, and manual workflow dispatches.

For trusted branch and version-tag builds, the workflow can decode the repository signing secret and produce a signed Release APK. Pushes to main publish signed build pre-releases; tags matching `v*` build a signed APK and AAB, then publish both as a versioned GitHub Release. Pull-request builds never receive release-signing secrets.

Configure these repository Actions secrets to enable CI signing:

- `SIGNING_KEYSTORE_BASE64`: base64-encoded JKS keystore
- `SIGNING_STORE_PASSWORD`: keystore password
- `SIGNING_KEY_PASSWORD`: private-key password
- `SIGNING_KEY_ALIAS`: key alias

The keystore and signing properties must never be committed to this repository. If signing secrets are not configured, CI still runs tests and lint but deliberately skips release publication rather than publishing an unsigned APK.

All distributable APKs and versioned AABs are published as GitHub Release assets; the workflow does not retain them as Actions artifacts.

Download the APK from [GitHub Releases](https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/releases).
