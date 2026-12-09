# Voice Mode Launcher — Release Notes

Voice Mode Launcher is a lightweight Android intent bridge that forwards supported Android assistant and voice-command requests to the voice experience in the separately installed official ChatGPT app.

## Highlights

- Handle Android `ACTION_ASSIST` and `ACTION_VOICE_COMMAND` intents.
- Select the app as the Android default digital assistant.
- Launch from automation tools using `tw.ericstar.chatgptvoicelauncher.OPEN_VOICE`.
- Launch through the `chatgptvoice://open` deep link.
- Open the fixed `https://chatgpt.com/voice` URL directly in package `com.openai.chatgpt`.

## Requirements

- Android 8.0 (API 26) or later.
- The official ChatGPT Android app must be installed.
- ChatGPT sign-in, microphone access, voice availability, and any plan restrictions are handled by the official app and remain subject to OpenAI's terms and service availability.

## Privacy and scope

- No microphone, Accessibility, or Internet permission is requested by this launcher.
- No audio is recorded and no hotword detection is implemented.
- The launcher does not collect, store, or transmit user data.
- The official ChatGPT app handles the voice session and its associated data under its own privacy policy.

## Privacy policy

https://pulipulichen.github.io/Android-APP-Privacy-Policies/tw.ericstar.chatgptvoicelauncher/index.html

## Important note

This is an independent third-party utility. It is not affiliated with, sponsored by, or endorsed by OpenAI. ChatGPT is a trademark of OpenAI.

## Downloads

- `app-release.apk` — signed Android package for direct installation.
- `app-release.aab` — signed Android App Bundle for Google Play Console upload; it is not for direct installation.
- `SHA256SUMS.txt` — SHA-256 checksums for both release files.

---

# Voice Mode Launcher（繁體中文）

Voice Mode Launcher 是輕量的 Android Intent 轉接工具，可將 Android 助理與語音指令轉交給另外安裝的官方 ChatGPT App，直接開啟語音模式。

## 功能

- 接收 Android `ACTION_ASSIST` 與 `ACTION_VOICE_COMMAND`。
- 可設定為 Android 預設數位助理。
- 支援自動化工具呼叫 `tw.ericstar.chatgptvoicelauncher.OPEN_VOICE`。
- 支援 `chatgptvoice://open` Deep Link。
- 直接將 `https://chatgpt.com/voice` 交由 `com.openai.chatgpt` 開啟。

## 系統需求

- Android 8.0（API 26）或更新版本。
- 必須另外安裝官方 ChatGPT Android App。
- ChatGPT 登入、麥克風存取、語音功能可用性與方案限制，均由官方 App 處理，並依 OpenAI 的條款及服務供應狀態為準。

## 隱私與功能範圍

- 本工具不要求麥克風、Accessibility 或 INTERNET 權限。
- 不錄音，也不實作常駐喚醒詞。
- 不蒐集、儲存或傳送使用者資料。
- 語音對話及相關資料由官方 ChatGPT App 依其隱私權政策處理。

## 隱私權政策

https://pulipulichen.github.io/Android-APP-Privacy-Policies/tw.ericstar.chatgptvoicelauncher/index.html

## 重要聲明

本工具是獨立第三方工具，與 OpenAI 沒有隸屬、贊助或背書關係。ChatGPT 為 OpenAI 的商標。

## 下載檔案

- `app-release.apk`：已簽署的 Android 安裝套件。
- `app-release.aab`：供 Google Play Console 上傳的已簽署 Android App Bundle，不能直接安裝。
- `SHA256SUMS.txt`：兩個發布檔案的 SHA-256 校驗值。
