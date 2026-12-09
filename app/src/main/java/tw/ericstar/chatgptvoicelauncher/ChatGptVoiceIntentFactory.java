package tw.ericstar.chatgptvoicelauncher;

import android.content.Intent;
import android.net.Uri;

/** Builds the exact intent that was verified to open ChatGPT Voice on-device. */
public final class ChatGptVoiceIntentFactory {
    public static final String CHATGPT_PACKAGE = "com.openai.chatgpt";
    public static final String VOICE_URL = "https://chatgpt.com/voice";
    public static final String ACTION_OPEN_VOICE =
            "tw.ericstar.chatgptvoicelauncher.OPEN_VOICE";
    public static final String ACTION_SHOW_MISSING_APP =
            "tw.ericstar.chatgptvoicelauncher.SHOW_MISSING_APP";

    private ChatGptVoiceIntentFactory() {
    }

    public static Intent createVoiceIntent() {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(VOICE_URL))
                .setPackage(CHATGPT_PACKAGE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}
