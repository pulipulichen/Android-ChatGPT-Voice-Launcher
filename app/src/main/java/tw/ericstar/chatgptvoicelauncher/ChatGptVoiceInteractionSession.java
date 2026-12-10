package tw.ericstar.chatgptvoicelauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.os.Bundle;
import android.service.voice.VoiceInteractionSession;

/** Hands a system assistant invocation to the latest saved launch target. */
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
            LaunchTarget target = new LauncherPreferences(context).target();
            int error = TargetLauncher.launch(context, target, this::startAssistantActivity);
            if (error != 0) {
                startAssistantActivity(HomeActivity.entry(context, false, error));
            }
        } catch (ActivityNotFoundException | SecurityException | IllegalStateException ignored) {
            // Android may dismiss the session before a recovery screen can open.
        } finally {
            finish();
        }
    }
}
