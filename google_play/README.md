# Google Play Publication Pack

This folder contains the proposed Google Play listing, Data safety guidance, review notes, graphic assets, and the GitHub Release description for the next public version.

**Status: prepared as a draft; not submitted to Google Play.** The Play App Signing arrangement, final listing title/artwork alignment, genuine phone screenshots, paid price/regions, and remaining Play Console declarations must be completed before publication.

## App identity

- Recommended Google Play title: **Voice Mode Launcher**
- Current in-app label in source: `ChatGPT Voice Launcher` (must be aligned with the approved public title before production)
- Android application ID: `tw.ericstar.chatgptvoicelauncher`
- Next prepared version: `1.0.1` (`versionCode`: `2`); the existing public `v1.0.0` release is the earlier APK build.
- Minimum Android: 8.0 / API 26
- Required Google Play target: Android 16 / API 36
- Default listing language: Traditional Chinese (Taiwan), `zh-TW`
- App type: App
- Suggested category: Tools
- Monetization: Paid download; final price and countries/regions are not yet selected
- No in-app purchases, ads, or subscriptions are planned for the initial release
- Suggested developer display name: Pulipuli Chen (must match the Play Console developer account identity)
- Public support email: `pulipuli.chen@gmail.com`
- Support website: <https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/issues>
- Project website: <https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher>
- Privacy policy: <https://pulipulichen.github.io/Android-APP-Privacy-Policies/tw.ericstar.chatgptvoicelauncher/index.html>

## Documents

- [Traditional Chinese store listing](store-listing.zh-TW.md)
- [Data safety declaration and source evidence](data-safety.md)
- [Google Android Play Policy Insights report](play-policy-insights-report.md)
- [Play Console submission checklist](play-console-checklist.md)
- [GitHub Release template](github-release-template.md)
- [Graphic assets and screenshot requirements](assets/README.md)

## Release blockers and decisions

1. **Target API:** the source must target API 36 for a new Google Play app submission after 2026-08-31. The build configuration now targets API 36 and was verified on CT 21221 with unit tests and lint.
2. **Brand-safe title:** OpenAI's brand guidance restricts model/product names in app titles and Google Play prohibits misleading affiliation. `Voice Mode Launcher` is the recommended neutral title. The app's current launcher label still says `ChatGPT Voice Launcher`; align it before production after confirming the final title.
3. **Privacy policy:** the app-specific English and Traditional Chinese policy is published in `pulipulichen/Android-APP-Privacy-Policies`. The explicit `index.html` URL has been verified publicly. The app's home screen now includes a clickable link to the same URL.
4. **Store screenshots:** the icon and feature graphic are prepared. At least two genuine phone screenshots are still required; capture them from the actual release build. Do not fabricate screenshots or use a mock-up as an app screenshot.
5. **Signing and AAB:** GitHub Actions APK signing is configured and verified against the RSA 4096-bit key in CT 21220; the certificate fingerprint matches, and a PBS backup of CT 21220 exists after key creation. Issue [#1](https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/issues/1) remains open for final Play App Signing/AAB verification. The version-tag workflow is prepared to build and publish a signed AAB. Keep the Play app-signing key and GitHub-distributed APK signing identity compatible if users are expected to update across both distribution channels.
6. **Price and regions:** the app is intended to be paid, but the exact price and distribution countries/regions remain undecided. Set the app as paid when creating it; decide the price before first publication.
7. **New personal developer account:** if the Play Console account is a personal account created after 2023-11-13, Google requires a closed test with at least 12 testers opted in continuously for 14 days before applying for production access.

## Scope statement

Voice Mode Launcher is an independent Android intent bridge. It does not provide ChatGPT, speech recognition, microphone capture, or always-on hotword detection. It launches the separately installed official ChatGPT app using the fixed `https://chatgpt.com/voice` URL. OpenAI handles sign-in, microphone access, audio capture, and the voice conversation inside its own app.
