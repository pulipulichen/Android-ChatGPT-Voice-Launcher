# Voice Mode Launcher

An Android Activity launcher for system assistant shortcuts and automation. It opens ChatGPT Voice by default.

The default target uses the existing ChatGPT Voice intent:

- Action: ACTION_VIEW
- URL: https://chatgpt.com/voice
- Package: com.openai.chatgpt

## Features

- Handles Android ASSIST and VOICE_COMMAND intents.
- Exposes a stable custom action for automation apps.
- Exposes the chatgptvoice://open deep link.
- Registers a VoiceInteractionService so Android can offer this app as a selectable digital assistant.
- Starts the configured app directly from the home screen, the system assistant, or an automation shortcut.
- Lets you edit and test the launch target, set automatic launch, and choose the theme.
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

## Configure a launch target

Open the menu and select **Settings → Launch target**. Choose an installed app or enter its package name. Enter an Intent action and, if your target requires them, a data URI, Activity class, categories, or MIME type. An Activity class may be given as a fully qualified name within the target package or as a relative name such as `.MainActivity`.

For a typical app launcher entry, try `android.intent.action.MAIN` with `android.intent.category.LAUNCHER` and clear the URI. If Android cannot resolve that combination, specify the app's exported Activity. Use **Test launch** to try the draft, then **Save settings** to apply it to all entry points. **Restore defaults** resets the draft to ChatGPT Voice.

Automatic launch runs when the launcher screen opens for the first time. Press Back from the target or reopen Voice Mode Launcher to access its settings.

## Set as the default digital assistant

1. Install and open Voice Mode Launcher once.
2. Tap **Digital assistant settings**.
3. In Android Settings, open Default apps, then Digital assistant app.
4. Select Voice Mode Launcher.
5. Invoke the system assistant gesture or hardware shortcut.

The exact Settings labels vary by Android vendor.

## Scope and limitations

The default configuration depends on the ChatGPT app handling https://chatgpt.com/voice. The chosen destination app is responsible for its own sign-in, audio and other functionality.

Selecting this app as the system digital assistant does not create an always-listening wake word. Hotword detection is intentionally out of scope. A separate trigger (system gesture, hardware button, or automation app) must send one of the supported intents.

No microphone permission is declared because this app never records audio. Audio capture and microphone permission prompts are handled by the official ChatGPT app.

## Google Play publication materials

The Google Play listing draft, Data safety evidence, Play Policy Insights result, store graphics, and GitHub Release template are maintained in [`google_play/`](google_play/README.md). The store listing and in-app label use `Voice Mode Launcher`.

## Continuous integration and releases

GitHub Actions runs unit tests, assembles the debug APK, and runs Android lint on pushes to main, pull requests, and manual workflow dispatches.

For trusted branch and version-tag builds, the workflow can decode the repository signing secret and produce a signed Release APK. Pushes to main publish signed APK pre-releases. Tags matching `v*` publish a versioned signed APK. Pull-request builds never receive release-signing secrets.

Configure these repository Actions secrets to enable CI signing:

- `SIGNING_KEYSTORE_BASE64`: base64-encoded JKS keystore
- `SIGNING_STORE_PASSWORD`: keystore password
- `SIGNING_KEY_PASSWORD`: private-key password
- `SIGNING_KEY_ALIAS`: key alias

The keystore and signing properties must never be committed to this repository. If signing secrets are not configured, CI still runs tests and lint but deliberately skips release publication rather than publishing an unsigned APK.

### Build a signed AAB for Google Play

1. Update the version in `app/build.gradle`. Set `versionCode` higher than every code already uploaded to Play Console.
2. Open **Actions → Build Release AAB → Run workflow** and select the trusted branch or tag to build.
3. Leave the release tag empty to use `v<versionName>`, or specify a matching tag such as `v1.1.0-play`. An existing tag must point to the selected commit. The workflow creates the Release when needed and keeps any bundle already published for that version.
4. Download the versioned `Voice-Mode-Launcher-<versionName>-<versionCode>.aab` from the linked Release and manually upload it to Play Console using the configured upload-key arrangement.

APK and AAB distributions are available as GitHub Release assets.

Download the APK from [GitHub Releases](https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/releases).
