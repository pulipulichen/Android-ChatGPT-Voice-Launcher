package tw.ericstar.chatgptvoicelauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.service.voice.VoiceInteractionSession;

/** Hands the system assistant invocation directly to the official ChatGPT app. */
public class ChatGptVoiceInteractionSession extends VoiceInteractionSession {
    private final Context context;

    public ChatGptVoiceInteractionSession(Context context) {
        super(context);
        this.context = context;
        setUiEnabled(false);
    }

    @Override
    public void onShow(Bundle args, int showFlags) {
        super.onShow(args, showFlags);

        try {
            startAssistantActivity(ChatGptVoiceIntentFactory.createVoiceIntent());
        } catch (RuntimeException exception) {
            Intent fallback = new Intent(context, MainActivity.class);
            fallback.setAction(ChatGptVoiceIntentFactory.ACTION_SHOW_MISSING_APP);
            try {
                startAssistantActivity(fallback);
            } catch (ActivityNotFoundException ignored) {
                // The system will dismiss the empty assistant session below.
            }
        }

        finish();
    }
}
