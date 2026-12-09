package tw.ericstar.chatgptvoicelauncher;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent launchIntent = getIntent();
        if (launchIntent != null
                && ChatGptVoiceIntentFactory.ACTION_SHOW_MISSING_APP.equals(launchIntent.getAction())) {
            showHome(getString(R.string.chatgpt_missing));
            return;
        }

        if (shouldOpenVoice(launchIntent)) {
            openChatGptVoice();
            return;
        }

        showHome(null);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        if (intent != null
                && ChatGptVoiceIntentFactory.ACTION_SHOW_MISSING_APP.equals(intent.getAction())) {
            showHome(getString(R.string.chatgpt_missing));
        } else if (shouldOpenVoice(intent)) {
            openChatGptVoice();
        }
    }

    private boolean shouldOpenVoice(Intent intent) {
        if (intent == null) {
            return false;
        }

        String action = intent.getAction();
        if (Intent.ACTION_ASSIST.equals(action)
                || Intent.ACTION_VOICE_COMMAND.equals(action)
                || ChatGptVoiceIntentFactory.ACTION_OPEN_VOICE.equals(action)) {
            return true;
        }

        if (Intent.ACTION_VIEW.equals(action)) {
            Uri data = intent.getData();
            return data != null
                    && "chatgptvoice".equalsIgnoreCase(data.getScheme())
                    && "open".equalsIgnoreCase(data.getHost());
        }

        return false;
    }

    private void openChatGptVoice() {
        try {
            startActivity(ChatGptVoiceIntentFactory.createVoiceIntent());
            finish();
        } catch (ActivityNotFoundException | SecurityException exception) {
            showHome(getString(R.string.chatgpt_missing));
        }
    }

    private void openDefaultAssistantSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
        } catch (ActivityNotFoundException exception) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void openPrivacyPolicy() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.privacy_policy_url)));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            // No browser is available to open the public policy page.
        }
    }

    private void showHome(String statusMessage) {
        ScrollView scrollView = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(24), dp(40), dp(24), dp(32));
        content.setBackgroundColor(getColor(R.color.surface));

        TextView eyebrow = new TextView(this);
        eyebrow.setText(R.string.eyebrow_label);
        eyebrow.setTextColor(getColor(R.color.accent));
        eyebrow.setTextSize(12);
        eyebrow.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        eyebrow.setGravity(Gravity.CENTER);
        add(content, eyebrow, 0, 0);

        TextView title = new TextView(this);
        title.setText(R.string.home_title);
        title.setTextColor(getColor(R.color.text_primary));
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        add(content, title, 0, 16);

        TextView description = new TextView(this);
        description.setText(R.string.home_description);
        description.setTextColor(getColor(R.color.text_secondary));
        description.setTextSize(16);
        description.setGravity(Gravity.CENTER);
        add(content, description, 0, 16);

        Button openButton = new Button(this);
        openButton.setText(R.string.open_voice_button);
        openButton.setAllCaps(false);
        openButton.setOnClickListener(view -> openChatGptVoice());
        add(content, openButton, dp(52), 32);

        Button assistantButton = new Button(this);
        assistantButton.setText(R.string.default_assistant_button);
        assistantButton.setAllCaps(false);
        assistantButton.setOnClickListener(view -> openDefaultAssistantSettings());
        add(content, assistantButton, dp(52), 12);

        TextView status = new TextView(this);
        status.setText(statusMessage == null ? getString(R.string.ready_status) : statusMessage);
        status.setTextColor(statusMessage == null
                ? getColor(R.color.text_secondary)
                : getColor(android.R.color.holo_red_dark));
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        add(content, status, 0, 24);

        TextView setupHint = new TextView(this);
        setupHint.setText(R.string.assistant_setup_hint);
        setupHint.setTextColor(getColor(R.color.text_secondary));
        setupHint.setTextSize(13);
        setupHint.setGravity(Gravity.CENTER);
        add(content, setupHint, 0, 24);

        TextView privacy = new TextView(this);
        privacy.setText(R.string.privacy_note);
        privacy.setTextColor(getColor(R.color.text_secondary));
        privacy.setTextSize(13);
        privacy.setGravity(Gravity.CENTER);
        add(content, privacy, 0, 24);

        TextView privacyLink = new TextView(this);
        privacyLink.setText(R.string.privacy_policy_link);
        privacyLink.setTextColor(getColor(R.color.accent));
        privacyLink.setTextSize(13);
        privacyLink.setGravity(Gravity.CENTER);
        privacyLink.setPaintFlags(privacyLink.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        privacyLink.setClickable(true);
        privacyLink.setOnClickListener(view -> openPrivacyPolicy());
        add(content, privacyLink, 0, 10);

        TextView wakeWord = new TextView(this);
        wakeWord.setText(R.string.wake_word_note);
        wakeWord.setTextColor(getColor(R.color.text_secondary));
        wakeWord.setTextSize(13);
        wakeWord.setGravity(Gravity.CENTER);
        add(content, wakeWord, 0, 12);

        scrollView.addView(content);
        setContentView(scrollView);
    }

    private void add(LinearLayout parent, View child, int height, int topMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height == 0 ? LinearLayout.LayoutParams.WRAP_CONTENT : height);
        params.topMargin = dp(topMarginDp);
        parent.addView(child, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
