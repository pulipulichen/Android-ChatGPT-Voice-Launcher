package tw.ericstar.chatgptvoicelauncher;

import android.content.Intent;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;

import java.util.EnumMap;
import java.util.Map;

final class TargetEditor {
    private final HomeActivity activity;
    private final LauncherPreferences preferences;
    private final Map<LaunchTarget.InvalidField, TextInputLayout> fields =
            new EnumMap<>(LaunchTarget.InvalidField.class);
    private LaunchTarget initialDraft;
    private MaterialTextView feedback;

    TargetEditor(HomeActivity activity, LaunchTarget initialDraft) {
        this.activity = activity;
        this.initialDraft = initialDraft;
        preferences = new LauncherPreferences(activity);
    }

    void populate(LinearLayout content) {
        fields.clear();
        addField(content, LaunchTarget.InvalidField.PACKAGE, R.string.target_package, false);
        activity.add(content, activity.button(R.string.target_pick_app, false,
                () -> new InstalledAppPicker(activity).show(packageName -> {
                    boolean replacingDefault = draft().equals(LaunchTarget.DEFAULT);
                    setValue(LaunchTarget.InvalidField.PACKAGE, packageName);
                    setValue(LaunchTarget.InvalidField.ACTIVITY, "");
                    if (replacingDefault && !ChatGptVoiceIntentFactory.CHATGPT_PACKAGE.equals(packageName)) {
                        setValue(LaunchTarget.InvalidField.ACTION, Intent.ACTION_MAIN);
                        setValue(LaunchTarget.InvalidField.URI, "");
                        setValue(LaunchTarget.InvalidField.CATEGORIES, Intent.CATEGORY_LAUNCHER);
                    }
                    fields.get(LaunchTarget.InvalidField.PACKAGE).setError(null);
                })), 4);
        addField(content, LaunchTarget.InvalidField.ACTION, R.string.target_action, true);
        addField(content, LaunchTarget.InvalidField.URI, R.string.target_uri, false);

        MaterialTextView advanced = activity.text(R.string.target_advanced,
                com.google.android.material.R.attr.textAppearanceTitleMedium);
        androidx.core.view.ViewCompat.setAccessibilityHeading(advanced, true);
        activity.add(content, advanced, 20);
        addField(content, LaunchTarget.InvalidField.ACTIVITY, R.string.target_activity, false);
        addField(content, LaunchTarget.InvalidField.CATEGORIES, R.string.target_categories, false);
        addField(content, LaunchTarget.InvalidField.MIME, R.string.target_mime, false);

        feedback = activity.text(0, com.google.android.material.R.attr.textAppearanceBodyMedium);
        feedback.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        feedback.setVisibility(View.GONE);
        activity.add(content, feedback, 8);
        activity.add(content, activity.button(R.string.target_test, false, this::test), 12);
        activity.add(content, activity.button(R.string.target_save, true, this::save), 4);
        activity.add(content, activity.button(R.string.target_reset, false,
                () -> {
                    put(LaunchTarget.DEFAULT);
                    clearErrors();
                }), 4);
        activity.add(content, activity.button(android.R.string.cancel, false, activity::showSettings), 4);
        put(initialDraft);
    }

    LaunchTarget draft() {
        return fields.isEmpty() ? initialDraft : new LaunchTarget(
                value(LaunchTarget.InvalidField.PACKAGE), value(LaunchTarget.InvalidField.ACTION),
                value(LaunchTarget.InvalidField.URI), value(LaunchTarget.InvalidField.ACTIVITY),
                value(LaunchTarget.InvalidField.CATEGORIES), value(LaunchTarget.InvalidField.MIME));
    }

    private void addField(LinearLayout content, LaunchTarget.InvalidField field, int label, boolean action) {
        TextInputLayout layout = new TextInputLayout(activity, null,
                action ? com.google.android.material.R.attr.textInputOutlinedExposedDropdownMenuStyle
                        : com.google.android.material.R.attr.textInputOutlinedStyle);
        layout.setHint(activity.getString(label));
        android.widget.EditText input;
        if (action) {
            MaterialAutoCompleteTextView options = new MaterialAutoCompleteTextView(layout.getContext());
            options.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_dropdown_item_1line,
                    new String[]{Intent.ACTION_VIEW, Intent.ACTION_MAIN, Intent.ACTION_VOICE_COMMAND}));
            options.setThreshold(0);
            input = options;
        } else {
            input = new TextInputEditText(layout.getContext());
        }
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        layout.addView(input, new LinearLayout.LayoutParams(-1, -2));
        activity.add(content, layout, fields.isEmpty() ? 0 : 12);
        fields.put(field, layout);
    }

    private String value(LaunchTarget.InvalidField field) {
        return fields.get(field).getEditText().getText().toString();
    }

    private void setValue(LaunchTarget.InvalidField field, String value) {
        android.widget.EditText input = fields.get(field).getEditText();
        if (input instanceof MaterialAutoCompleteTextView options) {
            options.setText(value, false);
        } else {
            input.setText(value);
        }
    }

    private void put(LaunchTarget target) {
        setValue(LaunchTarget.InvalidField.PACKAGE, target.packageName());
        setValue(LaunchTarget.InvalidField.ACTION, target.action());
        setValue(LaunchTarget.InvalidField.URI, target.uri());
        setValue(LaunchTarget.InvalidField.ACTIVITY, target.activityClass());
        setValue(LaunchTarget.InvalidField.CATEGORIES, target.categories());
        setValue(LaunchTarget.InvalidField.MIME, target.mimeType());
    }

    private void clearErrors() {
        for (TextInputLayout field : fields.values()) {
            field.setError(null);
        }
        feedback.setVisibility(View.GONE);
    }

    private LaunchTarget validatedDraft() {
        clearErrors();
        LaunchTarget target = draft();
        LaunchTarget.InvalidField invalid = target.validate(activity.getPackageName());
        if (invalid == null) {
            return target;
        }

        int message = switch (invalid) {
            case PACKAGE -> R.string.error_package;
            case SELF -> R.string.error_self;
            case ACTION -> R.string.error_action;
            case URI -> R.string.error_uri;
            case ACTIVITY -> R.string.error_activity;
            case CATEGORIES -> R.string.error_categories;
            case MIME -> R.string.error_mime;
        };
        TextInputLayout field = fields.get(invalid == LaunchTarget.InvalidField.SELF
                ? LaunchTarget.InvalidField.PACKAGE : invalid);
        field.setError(activity.getString(message));
        field.getEditText().requestFocus();
        return null;
    }

    private void test() {
        LaunchTarget target = validatedDraft();
        if (target == null) {
            return;
        }
        int error = TargetLauncher.launch(activity, target, activity::startActivity);
        if (error != 0) {
            feedback.setText(error);
            feedback.setTextColor(com.google.android.material.color.MaterialColors.getColor(
                    feedback, androidx.appcompat.R.attr.colorError));
            feedback.setVisibility(View.VISIBLE);
        } else if (!preferences.showFeedback()) {
            feedback.setText(R.string.launch_success);
            feedback.setTextColor(com.google.android.material.color.MaterialColors.getColor(
                    feedback, com.google.android.material.R.attr.colorOnSurface));
            feedback.setVisibility(View.VISIBLE);
        }
    }

    private void save() {
        LaunchTarget target = validatedDraft();
        if (target != null) {
            preferences.saveTarget(target);
            Toast.makeText(activity, R.string.target_saved, Toast.LENGTH_SHORT).show();
            activity.showSettings();
        }
    }
}
