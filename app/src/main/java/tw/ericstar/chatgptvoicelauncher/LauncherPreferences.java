package tw.ericstar.chatgptvoicelauncher;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Both the assistant session and UI live in the application process. */
final class LauncherPreferences {
    private final SharedPreferences preferences;

    LauncherPreferences(Context context) {
        preferences = context.getSharedPreferences("launcher_preferences", Context.MODE_PRIVATE);
    }

    LaunchTarget target() {
        LaunchTarget defaults = LaunchTarget.DEFAULT;
        return new LaunchTarget(preferences.getString("package", defaults.packageName()),
                preferences.getString("action", defaults.action()),
                preferences.getString("uri", defaults.uri()),
                preferences.getString("activity", defaults.activityClass()),
                preferences.getString("categories", defaults.categories()),
                preferences.getString("mime", defaults.mimeType()));
    }

    void saveTarget(LaunchTarget target) {
        preferences.edit()
                .putString("package", target.packageName())
                .putString("action", target.action())
                .putString("uri", target.uri())
                .putString("activity", target.activityClass())
                .putString("categories", target.categories())
                .putString("mime", target.mimeType())
                .apply();
    }

    boolean autoLaunch() {
        return preferences.getBoolean("auto_launch", false);
    }

    void setAutoLaunch(boolean value) {
        preferences.edit().putBoolean("auto_launch", value).apply();
    }

    boolean showFeedback() {
        return preferences.getBoolean("show_feedback", true);
    }

    void setShowFeedback(boolean value) {
        preferences.edit().putBoolean("show_feedback", value).apply();
    }

    int theme() {
        return preferences.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    void setTheme(int mode) {
        preferences.edit().putInt("theme", mode).apply();
    }
}
