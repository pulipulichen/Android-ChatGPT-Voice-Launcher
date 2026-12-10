package tw.ericstar.chatgptvoicelauncher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import java.util.Locale;

public final class ChatGptVoiceIntentFactory {
    public static final String CHATGPT_PACKAGE = "com.openai.chatgpt";
    public static final String VOICE_URL = "https://chatgpt.com/voice";
    public static final String ACTION_OPEN_VOICE =
            "tw.ericstar.chatgptvoicelauncher.OPEN_VOICE";

    private ChatGptVoiceIntentFactory() {
    }

    static Intent createIntent(Context context, LaunchTarget target) {
        Intent intent = new Intent(target.action())
                .setPackage(target.packageName())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Uri data = target.uri().isEmpty() ? null : Uri.parse(target.uri()).normalizeScheme();
        if (!target.mimeType().isEmpty()) {
            intent.setDataAndType(data, target.mimeType().toLowerCase(Locale.ROOT));
        } else {
            intent.setData(data);
        }
        if (!target.activityClass().isEmpty()) {
            intent.setComponent(new ComponentName(target.packageName(), target.componentClass()));
        }
        if (intent.getComponent() == null && Intent.ACTION_MAIN.equals(target.action())
                && data == null && target.mimeType().isEmpty()
                && (target.categoryNames().isEmpty()
                    || target.categoryNames().equals(java.util.Collections.singletonList(Intent.CATEGORY_LAUNCHER)))) {
            // Many launcher Activities declare LAUNCHER without DEFAULT. Use only the resolved
            // component and keep all action, data and flags under this app's control.
            Intent entry = context.getPackageManager().getLaunchIntentForPackage(target.packageName());
            if (entry != null && entry.getComponent() != null
                    && target.packageName().equals(entry.getComponent().getPackageName())) {
                intent.setComponent(entry.getComponent());
            }
        }
        for (String category : target.categoryNames()) {
            intent.addCategory(category);
        }
        return intent;
    }

    static boolean isVoiceTrigger(Intent intent) {
        if (intent == null) {
            return false;
        }
        String action = intent.getAction();
        if (Intent.ACTION_ASSIST.equals(action) || Intent.ACTION_VOICE_COMMAND.equals(action)
                || ACTION_OPEN_VOICE.equals(action)) {
            return true;
        }
        Uri data = intent.getData();
        return Intent.ACTION_VIEW.equals(action) && data != null
                && "chatgptvoice".equalsIgnoreCase(data.getScheme())
                && "open".equalsIgnoreCase(data.getHost());
    }
}
