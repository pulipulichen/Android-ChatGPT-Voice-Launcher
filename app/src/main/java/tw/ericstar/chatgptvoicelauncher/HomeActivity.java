package tw.ericstar.chatgptvoicelauncher;

import android.app.role.RoleManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

import java.util.ArrayList;
import java.util.Arrays;

public class HomeActivity extends AppCompatActivity {
    private static final String AUTO_START = "auto_start";
    private static final String LAUNCH_ERROR = "launch_error";
    private static final String PAGE = "page";
    private static final String DRAFT = "draft";
    private static final String GITHUB = "https://github.com/pulipulichen";
    private static final String REPOSITORY = GITHUB + "/Android-ChatGPT-Voice-Launcher";

    private enum Page {
        HOME(R.string.page_home), SETTINGS(R.string.page_settings),
        HELP(R.string.page_help), ABOUT(R.string.page_about), TARGET(R.string.target_title);

        final int title;

        Page(int title) {
            this.title = title;
        }
    }

    private LauncherPreferences preferences;
    private DrawerLayout drawer;
    private NavigationView navigation;
    private MaterialToolbar toolbar;
    private ScrollView scroller;
    private LinearLayout content;
    private MaterialTextView assistantStatus;
    private TargetEditor targetEditor;
    private Page page = Page.HOME;
    private int launchError;

    static Intent entry(Context context, boolean autoStart, int error) {
        return new Intent(context, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(AUTO_START, autoStart)
                .putExtra(LAUNCH_ERROR, error);
    }

    @Override
    protected void onCreate(Bundle state) {
        preferences = new LauncherPreferences(this);
        getDelegate().setLocalNightMode(preferences.theme());
        super.onCreate(state);
        DynamicColors.applyToActivityIfAvailable(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        boolean light = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) != Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(light);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightNavigationBars(light);

        buildShell();
        launchError = state == null ? getIntent().getIntExtra(LAUNCH_ERROR, 0)
                : state.getInt(LAUNCH_ERROR);
        ArrayList<String> draft = state == null ? null : state.getStringArrayList(DRAFT);
        if (draft != null) {
            targetEditor = new TargetEditor(this, new LaunchTarget(draft.get(0), draft.get(1),
                    draft.get(2), draft.get(3), draft.get(4), draft.get(5)));
        }
        showPage(state == null ? Page.HOME : Page.valueOf(state.getString(PAGE, Page.HOME.name())));
        if (state == null && launchError == 0 && getIntent().getBooleanExtra(AUTO_START, false)
                && preferences.autoLaunch()) {
            launchSavedTarget();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getIntExtra(LAUNCH_ERROR, 0) != 0) {
            launchError = intent.getIntExtra(LAUNCH_ERROR, 0);
            showPage(Page.HOME);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAssistantStatus();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString(PAGE, page.name());
        state.putInt(LAUNCH_ERROR, launchError);
        if (targetEditor != null) {
            LaunchTarget draft = targetEditor.draft();
            state.putStringArrayList(DRAFT, new ArrayList<>(Arrays.asList(draft.packageName(),
                    draft.action(), draft.uri(), draft.activityClass(), draft.categories(),
                    draft.mimeType())));
        }
        super.onSaveInstanceState(state);
    }

    private void buildShell() {
        drawer = new DrawerLayout(this);
        drawer.setId(R.id.launcher_drawer);
        drawer.setBackgroundColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface, 0));

        LinearLayout main = column();
        toolbar = new MaterialToolbar(this);
        main.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));
        scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        main.addView(scroller, new LinearLayout.LayoutParams(-1, 0, 1));
        FrameLayout pageFrame = new FrameLayout(this);
        scroller.addView(pageFrame, new ScrollView.LayoutParams(-1, -2));
        content = column();
        content.setPadding(dp(24), dp(20), dp(24), dp(24));
        FrameLayout.LayoutParams pageSize = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        pageFrame.addView(content, pageSize);
        pageFrame.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int width = Math.min(right - left, dp(600));
            if (pageSize.width != width) {
                pageSize.width = width;
                content.setLayoutParams(pageSize);
            }
        });
        drawer.addView(main, new DrawerLayout.LayoutParams(-1, -1));

        LinearLayout panel = column();
        panel.setBackgroundColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorSurfaceContainerLow, 0));
        navigation = new NavigationView(this);
        navigation.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        LinearLayout header = column();
        header.setPadding(dp(24), dp(24), dp(24), dp(12));
        header.addView(appIcon(52));
        add(header, text(R.string.app_name, com.google.android.material.R.attr.textAppearanceTitleLarge), 12);
        add(header, text(R.string.drawer_description, com.google.android.material.R.attr.textAppearanceBodyMedium), 4);
        navigation.addHeaderView(header);
        for (Page destination : new Page[]{Page.HOME, Page.SETTINGS, Page.HELP, Page.ABOUT}) {
            int group = destination.ordinal() < Page.HELP.ordinal() ? 1 : 2;
            navigation.getMenu().add(group, destination.title, Menu.NONE, destination.title).setCheckable(true);
        }
        navigation.setNavigationItemSelectedListener(item -> {
            for (Page destination : Page.values()) {
                if (destination.title == item.getItemId()) {
                    showPage(destination);
                    break;
                }
            }
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });
        panel.addView(navigation, new LinearLayout.LayoutParams(-1, 0, 1));
        MaterialTextView footer = text(R.string.drawer_footer, com.google.android.material.R.attr.textAppearanceLabelMedium);
        footer.setPadding(dp(24), dp(12), dp(24), dp(16));
        panel.addView(footer);
        int drawerWidth = Math.min(dp(320), getResources().getDisplayMetrics().widthPixels - dp(56));
        drawer.addView(panel, new DrawerLayout.LayoutParams(drawerWidth, -1, GravityCompat.START));
        drawer.setDrawerTitle(GravityCompat.START, getString(R.string.open_menu));
        ViewCompat.setOnApplyWindowInsetsListener(drawer, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            int bottom = Math.max(bars.bottom, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom);
            main.setPadding(bars.left, bars.top, bars.right, bottom);
            panel.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        setContentView(drawer);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerVisible(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else if (page == Page.TARGET) {
                    showPage(Page.SETTINGS);
                } else if (page != Page.HOME) {
                    showPage(Page.HOME);
                } else {
                    finish();
                }
            }
        });
    }

    void showSettings() {
        showPage(Page.SETTINGS);
    }

    private void showPage(Page destination) {
        page = destination;
        if (destination != Page.TARGET) {
            targetEditor = null;
        }
        boolean editing = destination == Page.TARGET;
        drawer.setDrawerLockMode(editing ? DrawerLayout.LOCK_MODE_LOCKED_CLOSED : DrawerLayout.LOCK_MODE_UNLOCKED);
        toolbar.setTitle(destination == Page.HOME ? R.string.app_name : destination.title);
        toolbar.setNavigationIcon(editing ? R.drawable.ic_back : R.drawable.ic_menu);
        toolbar.setNavigationContentDescription(editing ? R.string.go_back : R.string.open_menu);
        toolbar.setNavigationOnClickListener(view -> {
            if (editing) {
                showSettings();
            } else {
                drawer.openDrawer(GravityCompat.START);
            }
        });
        navigation.setCheckedItem(editing ? Page.SETTINGS.title : destination.title);
        scroller.scrollTo(0, 0);
        content.removeAllViews();
        assistantStatus = null;
        switch (destination) {
            case HOME -> showHome();
            case SETTINGS -> showSettingsContents();
            case HELP -> showHelp();
            case ABOUT -> showAbout();
            case TARGET -> {
                if (targetEditor == null) {
                    targetEditor = new TargetEditor(this, preferences.target());
                }
                targetEditor.populate(content);
            }
        }
    }

    private void showHome() {
        ImageView icon = appIcon(80);
        LinearLayout.LayoutParams iconSize = (LinearLayout.LayoutParams) icon.getLayoutParams();
        iconSize.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(icon);
        MaterialTextView title = text(R.string.home_title, com.google.android.material.R.attr.textAppearanceHeadlineMedium);
        title.setGravity(Gravity.CENTER);
        add(content, title, 16);
        MaterialTextView description = text(R.string.home_description, com.google.android.material.R.attr.textAppearanceBodyLarge);
        description.setGravity(Gravity.CENTER);
        add(content, description, 8);
        add(content, button(R.string.open_voice_button, true, this::launchSavedTarget), 24);
        if (launchError != 0) {
            MaterialTextView error = text(launchError, com.google.android.material.R.attr.textAppearanceBodyMedium);
            error.setTextColor(MaterialColors.getColor(error, androidx.appcompat.R.attr.colorError));
            error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            add(content, error, 8);
            add(content, button(R.string.target_title, false, () -> showPage(Page.TARGET)), 4);
        }
        assistantStatus = text(R.string.assistant_not_selected, com.google.android.material.R.attr.textAppearanceBodyMedium);
        add(content, assistantStatus, 24);
        updateAssistantStatus();
        add(content, button(R.string.default_assistant_button, false, this::openAssistantSettings), 8);
        add(content, button(R.string.page_help, false, () -> showPage(Page.HELP)), 8);
    }

    private void launchSavedTarget() {
        int previousError = launchError;
        launchError = TargetLauncher.launch(this, preferences.target(), this::startActivity);
        if (launchError != 0 || previousError != 0) {
            showPage(Page.HOME);
        }
    }

    private void showSettingsContents() {
        LaunchTarget target = preferences.target();
        add(content, button(R.string.target_title, false, () -> showPage(Page.TARGET)), 0);
        MaterialTextView summary = text(0, com.google.android.material.R.attr.textAppearanceBodyMedium);
        String displayName = getString(R.string.target_custom_package);
        try {
            PackageManager manager = getPackageManager();
            displayName = manager.getApplicationLabel(manager.getApplicationInfo(target.packageName(), 0)).toString();
        } catch (PackageManager.NameNotFoundException ignored) {
            if (ChatGptVoiceIntentFactory.CHATGPT_PACKAGE.equals(target.packageName())) {
                displayName = "ChatGPT";
            }
        }
        summary.setText(getString(R.string.target_summary, displayName, target.packageName(), target.action(),
                target.uri().isEmpty() ? getString(R.string.target_no_uri) : target.uri()));
        add(content, summary, 4);
        heading(R.string.settings_launch_behavior);
        add(content, toggle(R.string.settings_auto_launch, preferences.autoLaunch(), preferences::setAutoLaunch), 4);
        add(content, text(R.string.settings_auto_launch_hint, com.google.android.material.R.attr.textAppearanceBodyMedium), 0);
        add(content, toggle(R.string.settings_feedback, preferences.showFeedback(), preferences::setShowFeedback), 8);
        heading(R.string.settings_appearance);
        add(content, themeDropdown(), 8);
        heading(R.string.settings_system);
        add(content, button(R.string.default_assistant_button, false, this::openAssistantSettings), 8);
    }

    private MaterialSwitch toggle(int label, boolean checked, java.util.function.Consumer<Boolean> action) {
        MaterialSwitch toggle = new MaterialSwitch(this);
        toggle.setText(label);
        toggle.setMinHeight(dp(48));
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((view, value) -> action.accept(value));
        return toggle;
    }

    private TextInputLayout themeDropdown() {
        int[] modes = {AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.MODE_NIGHT_YES};
        String[] labels = {getString(R.string.theme_system), getString(R.string.theme_light),
                getString(R.string.theme_dark)};
        TextInputLayout layout = new TextInputLayout(this, null,
                com.google.android.material.R.attr.textInputOutlinedExposedDropdownMenuStyle);
        layout.setHint(getString(R.string.settings_theme));
        MaterialAutoCompleteTextView dropdown = new MaterialAutoCompleteTextView(layout.getContext());
        dropdown.setInputType(InputType.TYPE_NULL);
        layout.addView(dropdown, new LinearLayout.LayoutParams(-1, -2));
        dropdown.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, labels));
        for (int index = 0; index < modes.length; index++) {
            if (modes[index] == preferences.theme()) {
                dropdown.setText(labels[index], false);
            }
        }
        dropdown.setOnItemClickListener((parent, view, position, id) -> {
            preferences.setTheme(modes[position]);
            getDelegate().setLocalNightMode(modes[position]);
        });
        return layout;
    }

    private void showHelp() {
        heading(R.string.help_assistant_title);
        add(content, text(R.string.help_assistant, com.google.android.material.R.attr.textAppearanceBodyLarge), 8);
        add(content, button(R.string.default_assistant_button, false, this::openAssistantSettings), 8);
        heading(R.string.help_automation_title);
        add(content, text(R.string.help_automation, com.google.android.material.R.attr.textAppearanceBodyLarge), 8);
        for (String value : new String[]{ChatGptVoiceIntentFactory.ACTION_OPEN_VOICE,
                "chatgptvoice://open", Intent.ACTION_ASSIST, Intent.ACTION_VOICE_COMMAND}) {
            MaterialTextView code = text(0, com.google.android.material.R.attr.textAppearanceBodyMedium);
            code.setText(value);
            code.setTextIsSelectable(true);
            add(content, code, 12);
        }
        add(content, text(R.string.wake_word_note, com.google.android.material.R.attr.textAppearanceBodyMedium), 20);
    }

    private void showAbout() {
        content.addView(appIcon(64));
        add(content, text(R.string.app_name, com.google.android.material.R.attr.textAppearanceHeadlineSmall), 12);
        try {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            MaterialTextView version = text(0, com.google.android.material.R.attr.textAppearanceBodyMedium);
            long code = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(info);
            version.setText(getString(R.string.about_version, info.versionName, code));
            add(content, version, 4);
        } catch (PackageManager.NameNotFoundException ignored) {
            // The package manager may be momentarily unavailable.
        }
        add(content, text(R.string.about_independent, com.google.android.material.R.attr.textAppearanceBodyMedium), 12);
        add(content, button(R.string.about_author, false, () -> openLink(GITHUB)), 16);
        add(content, button(R.string.about_source, false, () -> openLink(REPOSITORY)), 8);
        add(content, button(R.string.about_issues, false, () -> openLink(REPOSITORY + "/issues")), 8);
        add(content, button(R.string.about_updates, false, () -> openLink(REPOSITORY + "/releases")), 8);
        add(content, button(R.string.privacy_policy_link, false, () -> openLink(getString(R.string.privacy_policy_url))), 8);
    }

    private void updateAssistantStatus() {
        if (assistantStatus != null) {
            assistantStatus.setText(isDefaultAssistant() ? R.string.assistant_selected : R.string.assistant_not_selected);
        }
    }

    private boolean isDefaultAssistant() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager roles = getSystemService(RoleManager.class);
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_ASSISTANT)
                    && roles.isRoleHeld(RoleManager.ROLE_ASSISTANT)) {
                return true;
            }
        }
        try {
            ComponentName assistant = ComponentName.unflattenFromString(
                    java.util.Objects.toString(Settings.Secure.getString(getContentResolver(), "assistant"), ""));
            return assistant != null && getPackageName().equals(assistant.getPackageName());
        } catch (SecurityException ignored) {
            return false;
        }
    }

    private void openAssistantSettings() {
        for (String action : new String[]{Settings.ACTION_VOICE_INPUT_SETTINGS,
                Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS, Settings.ACTION_SETTINGS}) {
            try {
                startActivity(new Intent(action));
                return;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // Try the next Android settings entry point.
            }
        }
        Toast.makeText(this, R.string.link_unavailable, Toast.LENGTH_SHORT).show();
    }

    private void openLink(String link) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            Toast.makeText(this, R.string.link_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void heading(int label) {
        MaterialTextView heading = text(label, com.google.android.material.R.attr.textAppearanceTitleMedium);
        ViewCompat.setAccessibilityHeading(heading, true);
        add(content, heading, 20);
    }

    LinearLayout column() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    MaterialTextView text(int label, int appearance) {
        MaterialTextView text = new MaterialTextView(this);
        android.util.TypedValue style = new android.util.TypedValue();
        if (getTheme().resolveAttribute(appearance, style, true)) {
            text.setTextAppearance(style.resourceId);
        }
        if (label != 0) {
            text.setText(label);
        }
        return text;
    }

    MaterialButton button(int label, boolean primary, Runnable action) {
        MaterialButton button = new MaterialButton(this, null, primary
                ? com.google.android.material.R.attr.materialButtonStyle
                : com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(label);
        button.setMinHeight(dp(48));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    void add(LinearLayout parent, View view, int topMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(topMargin);
        parent.addView(view, params);
    }

    private ImageView appIcon(int size) {
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(size), dp(size)));
        return icon;
    }

    int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
