# Google Play 商店資訊（繁體中文／台灣）

## App 名稱

**Voice Mode Launcher**

- 字元上限：30
- 本文案：19 字元

## 簡短說明

透過 Android 助理與捷徑啟動指定 App，預設開啟 ChatGPT 語音模式

- 字元上限：80

## 完整說明

Voice Mode Launcher 是一款輕量的 Android Intent 轉接工具，讓你從 Android 數位助理入口、語音指令或自訂捷徑，開啟使用者設定的 App。預設會啟動 ChatGPT 語音模式。

**主要功能**

- 接收 Android `ASSIST` 與 `VOICE_COMMAND` 系統 Intent。
- 可設定為 Android 的預設數位助理。
- 提供自動化工具可呼叫的自訂 Intent：`tw.ericstar.chatgptvoicelauncher.OPEN_VOICE`。
- 提供 `chatgptvoice://open` Deep Link。
- 可設定及測試目標 App、Intent Action、URI、Activity 類別、Categories 與 MIME 類型。

**隱私與權限**

- 不要求麥克風、相機、位置、聯絡人或儲存空間權限。
- 不使用 Accessibility Service，不常駐監聽，也不偵測喚醒詞。
- 不自行錄音、辨識語音或保存對話。
- 不含廣告、分析追蹤或開發者後端。
- 啟動設定儲存在裝置上。啟動時，所選的 App 會收到你設定的 Intent 資料。開發者不接收這些資料。

**使用前須知**

- 使用預設的 ChatGPT 語音模式時，請先安裝官方 ChatGPT App。
- 登入、麥克風存取、語音處理與對話由官方 ChatGPT App 負責，並依其帳號資格、地區、服務可用性及使用條款為準。
- 本工具不提供 ChatGPT 服務，也不繞過官方登入、方案或使用限制。
- 設定為預設數位助理後，系統助理手勢或硬體按鍵可啟動本工具；這不代表啟用常駐喚醒詞。
- Android 各品牌的預設數位助理設定位置可能不同。

**系統需求**

- Android 8.0（API 26）或更新版本。

**第三方關係聲明**

Voice Mode Launcher 是由獨立開發者提供的第三方工具，與 OpenAI 沒有隸屬、合作或背書關係。ChatGPT 為 OpenAI 的商標。

## 其他 Play Console 欄位建議

- 預設語言：繁體中文（台灣）`zh-TW`
- App 類型：App
- 分類：工具（Tools）
- 價格：付費（實際價格待決定）
- 開發者名稱：以 Play Console 帳戶公開名稱為準；建議使用 `Pulipuli Chen`
- 聯絡電子郵件：`pulipuli.chen@gmail.com`
- 支援網站：<https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher/issues>
- 網站：<https://github.com/pulipulichen/Android-ChatGPT-Voice-Launcher>
- 隱私權政策：<https://pages.pulipuli.info/tw.ericstar.chatgptvoicelauncher/>
