# Google Play Console submission checklist

## 1. Create the app

- [ ] Select default language: Traditional Chinese (Taiwan), `zh-TW`.
- [ ] App name: `Voice Mode Launcher` (recommended; align the in-app label before production).
- [ ] App or game: App.
- [ ] Pricing: Paid. Choose the exact price before publication.
- [ ] Package name: `tw.ericstar.chatgptvoicelauncher` (permanent; do not change after app creation).
- [ ] Support email: `pulipuli.chen@gmail.com`.
- [ ] Accept Developer Program Policies, US export laws, and Play App Signing terms.

## 2. Main store listing

- [ ] Copy the title, short description, and full description from `store-listing.zh-TW.md`.
- [ ] Category: Tools.
- [ ] Add the app icon: `assets/app-icon-512.png` (512 × 512 RGBA PNG, 4 KB; within the 1 MB limit).
- [ ] Add the feature graphic: `../assets/google_play_feature_cover.png` (1024 × 500 RGB PNG, no alpha); update its headline to match the final listing title.
- [ ] Capture at least two genuine screenshots across the supported device types from the release build. For stronger phone listing eligibility, provide four portrait screenshots at 1080 × 1920 or higher (9:16), or four landscape screenshots at 1920 × 1080 or higher (16:9). If tablet distribution is enabled, add at least four tablet screenshots. Do not create mock screenshots or depict features that do not exist.
- [ ] Add concise alt text (140 characters or fewer) for each image.
- [ ] Add the support website and public developer contact email.
- [ ] Confirm the app title and icon do not imply OpenAI ownership, endorsement, or official status.

## 3. App content declarations

- [ ] Privacy policy: enter <https://pulipulichen.github.io/Android-APP-Privacy-Policies/tw.ericstar.chatgptvoicelauncher/index.html> after confirming it loads without login.
- [ ] Ads: No.
- [ ] App access: no login or reviewer credentials required for the launcher itself. Explain that the separate ChatGPT app may require its own sign-in.
- [ ] Target audience: not designed for children under 13; choose only age groups appropriate to the intended 13+ audience.
- [ ] Content rating: complete the IARC questionnaire truthfully. The app is a utility/intent bridge and does not itself host user-generated content, audio, or conversations. Do not pre-assign a rating; use the rating returned by the questionnaire.
- [ ] Data safety: use the source-based answers in `data-safety.md`, after re-auditing the exact release AAB.
- [ ] Complete any additional policy declarations shown by Play Console.

## 4. Build and signing

- [ ] Compile SDK and target SDK are 36 or higher.
- [ ] Build a signed Android App Bundle (`.aab`) for Play Console.
- [ ] Complete the production keystore workflow tracked by [issue #1](https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/issues/1).
- [ ] Configure Play App Signing. Decide deliberately whether the existing project key will be imported as the app-signing key or used as an upload key; keep the GitHub APK signing identity compatible with the Play app-signing certificate if cross-channel updates are expected.
- [ ] Verify AAB/APK signatures and inspect the final merged manifest.
- [ ] Increment `versionCode` for every subsequent Play upload.

## 5. Testing and rollout

- [ ] Run internal testing first and verify installation, first launch, assistant selection, `ACTION_ASSIST`, `ACTION_VOICE_COMMAND`, custom action, and `chatgptvoice://open`.
- [ ] If the developer account is personal and was created after 2023-11-13, run a closed test with at least 12 testers opted in continuously for 14 days before applying for production access.
- [ ] Review pre-launch report and fix any blocking issues.
- [ ] Choose distribution countries/regions and paid price.
- [ ] Submit for review; Google approval is not guaranteed by completing this checklist.

## 6. Next release metadata

- Version name: `1.0.1`
- Version code: `2`
- GitHub tag: `v1.0.1`
- GitHub Release title: `Voice Mode Launcher v1.0.1`
- GitHub public assets: signed release APK, signed AAB for Play Console, and SHA-256 checksums.
- Play Console upload: signed AAB.
