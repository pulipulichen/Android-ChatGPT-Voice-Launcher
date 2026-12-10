package tw.ericstar.chatgptvoicelauncher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Exported entry point for the launcher and existing external shortcuts. */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent incoming = getIntent();
        if (ChatGptVoiceIntentFactory.isVoiceTrigger(incoming)) {
            LaunchTarget target = new LauncherPreferences(this).target();
            int error = TargetLauncher.launch(this, target, this::startActivity);
            if (error != 0) {
                startActivity(HomeActivity.entry(this, false, error));
            }
        } else {
            boolean fromLauncher = Intent.ACTION_MAIN.equals(incoming.getAction())
                    && incoming.hasCategory(Intent.CATEGORY_LAUNCHER);
            startActivity(HomeActivity.entry(this, fromLauncher, 0));
        }
        finish();
    }
}
