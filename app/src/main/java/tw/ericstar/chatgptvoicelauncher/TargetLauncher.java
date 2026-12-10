package tw.ericstar.chatgptvoicelauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.os.FileUriExposedException;
import android.widget.Toast;

final class TargetLauncher {
    interface StartActivity {
        void start(Intent intent);
    }

    private TargetLauncher() {
    }

    /** Returns zero on success, otherwise the message resource for the failure. */
    static int launch(Context context, LaunchTarget target, StartActivity starter) {
        if (target.validate(context.getPackageName()) != null) {
            return R.string.launch_invalid;
        }
        try {
            starter.start(ChatGptVoiceIntentFactory.createIntent(context, target));
        } catch (ActivityNotFoundException exception) {
            return R.string.launch_missing;
        } catch (SecurityException | FileUriExposedException exception) {
            return R.string.launch_denied;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            return R.string.launch_unavailable;
        }
        if (new LauncherPreferences(context).showFeedback()) {
            Toast.makeText(context, R.string.launch_success, Toast.LENGTH_SHORT).show();
        }
        return 0;
    }
}
